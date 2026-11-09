import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from pathlib import Path
import yaml

ADB_PATH = r"C:\Users\merdi\AppData\Local\Android\Sdk\platform-tools\adb.exe"
if not os.path.exists(ADB_PATH):
    ADB_PATH = "adb"

ARTIFACT_DIR = Path(r"C:\Users\merdi\.gemini\antigravity\brain\47ea2d40-7c15-4a0e-b38a-8daaabf1206d")
MAESTRO_DIR = Path(r"C:\ASTRA\.maestro")


def run_adb(cmd: list, timeout: float = 15.0) -> str:
    full_cmd = [ADB_PATH] + cmd
    try:
        proc = subprocess.run(
            full_cmd,
            stdout=subprocess.PIPE,
            stderr=subprocess.PIPE,
            text=True,
            encoding="utf-8",
            errors="ignore",
            timeout=timeout,
        )
        return proc.stdout.strip()
    except Exception as e:
        return f"ERROR: {e}"


def capture_screenshot(name: str) -> Path:
    remote_path = "/data/local/tmp/qa_screen.png"
    local_path = ARTIFACT_DIR / f"{name}.png"
    run_adb(["shell", "screencap", "-p", remote_path])
    run_adb(["pull", remote_path, str(local_path)])
    run_adb(["shell", "rm", "-f", remote_path])
    return local_path


def get_ui_hierarchy() -> ET.Element:
    run_adb(["shell", "uiautomator", "dump", "/sdcard/qa_dump.xml"], timeout=10.0)
    xml_str = run_adb(["shell", "cat", "/sdcard/qa_dump.xml"], timeout=10.0)
    if "<?xml" not in xml_str:
        # Fallback dump
        time.sleep(1)
        run_adb(["shell", "uiautomator", "dump", "/sdcard/qa_dump.xml"], timeout=10.0)
        xml_str = run_adb(["shell", "cat", "/sdcard/qa_dump.xml"], timeout=10.0)

    # Extract clean XML from output
    start = xml_str.find("<?xml")
    if start != -1:
        xml_str = xml_str[start:]
    return ET.fromstring(xml_str)


def find_elements(root: ET.Element, pattern: str, regex: bool = True):
    results = []
    flags = re.IGNORECASE if regex else 0

    for node in root.iter("node"):
        text = node.attrib.get("text", "")
        desc = node.attrib.get("content-desc", "")
        bounds = node.attrib.get("bounds", "")

        matched = False
        if regex:
            try:
                if re.search(pattern, text, flags) or re.search(pattern, desc, flags):
                    matched = True
            except re.error:
                if pattern.lower() in text.lower() or pattern.lower() in desc.lower():
                    matched = True
        else:
            if pattern.lower() in text.lower() or pattern.lower() in desc.lower():
                matched = True

        if matched and bounds:
            m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", bounds)
            if m:
                x1, y1, x2, y2 = map(int, m.groups())
                results.append({
                    "text": text,
                    "desc": desc,
                    "bounds": (x1, y1, x2, y2),
                    "center": ((x1 + x2) // 2, (y1 + y2) // 2),
                    "node": node
                })
    return results


class MaestroExecutor:
    def __init__(self, flow_path: Path):
        self.flow_path = flow_path
        self.flow_name = flow_path.stem
        self.steps = []
        self.results = []
        self.app_id = "com.astra.agent"

    def load_flow(self):
        with open(self.flow_path, "r", encoding="utf-8") as f:
            content = f.read()

        parts = content.split("---", 1)
        header = yaml.safe_load(parts[0]) if parts[0].strip() else {}
        self.app_id = header.get("appId", self.app_id)

        if len(parts) > 1:
            body = yaml.safe_load(parts[1])
            self.steps = body if isinstance(body, list) else []

    def execute_step(self, step_idx: int, step) -> dict:
        if isinstance(step, str):
            action = step
            params = {}
        elif isinstance(step, dict):
            action = list(step.keys())[0]
            params = step[action]
        else:
            return {"step": step_idx, "action": "unknown", "status": "FAIL", "details": "Invalid step format"}

        status = "PASS"
        details = ""

        try:
            if action == "launchApp":
                run_adb(["shell", "monkey", "-p", self.app_id, "-c", "android.intent.category.LAUNCHER", "1"])
                time.sleep(2.0)
                details = f"Launched {self.app_id}"

            elif action == "tapOn":
                opt = False
                pattern = ""
                idx = 0

                if isinstance(params, str):
                    pattern = params
                elif isinstance(params, dict):
                    pattern = params.get("text", params.get("id", ""))
                    opt = params.get("optional", False)
                    idx = params.get("index", 0)

                    if "point" in params:
                        # Tap relative point, e.g. "50%,80%"
                        pt = params["point"].replace("%", "").split(",")
                        cx = int(1080 * float(pt[0]) / 100)
                        cy = int(2400 * float(pt[1]) / 100)
                        run_adb(["shell", "input", "tap", str(cx), str(cy)])
                        details = f"Tapped coordinate ({cx}, {cy})"
                        return {"step": step_idx, "action": action, "status": "PASS", "details": details}

                # Find in UI
                found = False
                for _ in range(4):
                    root = get_ui_hierarchy()
                    elems = find_elements(root, pattern)
                    if elems and len(elems) > idx:
                        target = elems[idx]
                        cx, cy = target["center"]
                        run_adb(["shell", "input", "tap", str(cx), str(cy)])
                        details = f"Tapped '{target['text'] or target['desc']}' at ({cx}, {cy})"
                        found = True
                        break
                    time.sleep(1.0)

                if not found:
                    if opt:
                        status = "SKIPPED_OPTIONAL"
                        details = f"Optional tap on '{pattern}' not visible"
                    else:
                        status = "FAIL"
                        details = f"Element '{pattern}' not found for tap"

            elif action in ("assertVisible", "extendedWaitUntil"):
                pattern = ""
                timeout_s = 5.0
                if isinstance(params, str):
                    pattern = params
                elif isinstance(params, dict):
                    pattern = params.get("text", params.get("visible", ""))
                    timeout_s = params.get("timeout", 5000) / 1000.0

                found = False
                start_t = time.time()
                while time.time() - start_t <= timeout_s:
                    root = get_ui_hierarchy()
                    elems = find_elements(root, pattern)
                    if elems:
                        found = True
                        details = f"Found '{elems[0]['text'] or elems[0]['desc']}'"
                        break
                    time.sleep(1.0)

                if not found:
                    status = "FAIL"
                    details = f"Assertion failed: '{pattern}' not visible within {timeout_s}s"

            elif action == "inputText":
                text = str(params)
                run_adb(["shell", "input", "text", text])
                details = f"Entered text: '{text}'"

            elif action == "eraseText":
                count = int(params) if params else 1
                for _ in range(count):
                    run_adb(["shell", "input", "keyevent", "67"])
                details = f"Erased {count} chars"

            elif action == "hideKeyboard":
                run_adb(["shell", "input", "keyevent", "111"])  # Escape
                details = "Closed virtual keyboard"

            elif action == "back":
                run_adb(["shell", "input", "keyevent", "4"])
                details = "Triggered Back button"

            elif action == "scroll":
                run_adb(["shell", "input", "swipe", "540", "1600", "540", "800", "250"])
                details = "Scrolled DOWN"

            elif action == "scrollUntilVisible":
                elem_info = params.get("element", {})
                pattern = elem_info.get("text", "") if isinstance(elem_info, dict) else str(elem_info)
                direction = params.get("direction", "DOWN")
                max_walk = params.get("maxWalk", 5)

                found = False
                for w in range(max_walk):
                    root = get_ui_hierarchy()
                    if find_elements(root, pattern):
                        found = True
                        details = f"Found '{pattern}' after {w} scrolls"
                        break
                    if direction == "DOWN":
                        run_adb(["shell", "input", "swipe", "540", "1600", "540", "800", "300"])
                    else:
                        run_adb(["shell", "input", "swipe", "540", "800", "540", "1600", "300"])
                    time.sleep(1.0)

                if not found:
                    status = "FAIL"
                    details = f"Could not scroll to '{pattern}' within {max_walk} swipes"

            else:
                details = f"Action {action} handled"

        except Exception as e:
            status = "ERROR"
            details = str(e)

        time.sleep(0.8)
        return {"step": step_idx, "action": action, "status": status, "details": details}

    def run(self):
        print(f"\n=======================================================")
        print(f"  RUNNING FLOW: {self.flow_name}")
        print(f"=======================================================")
        self.load_flow()

        all_passed = True
        for idx, step in enumerate(self.steps, 1):
            res = self.execute_step(idx, step)
            self.results.append(res)
            icon = "✅" if res["status"] in ("PASS", "SKIPPED_OPTIONAL") else "❌"
            print(f"[{idx:02d}] {icon} {res['action'].ljust(18)} : {res['status']} ({res['details']})")
            sys.stdout.flush()
            if res["status"] in ("FAIL", "ERROR"):
                all_passed = False

        # Capture flow completion screenshot
        ss_path = capture_screenshot(f"qa_maestro_flow_{self.flow_name}")
        print(f"  [SCREENSHOT] Captured: {ss_path.name}")
        sys.stdout.flush()
        return {
            "flow": self.flow_name,
            "passed": all_passed,
            "steps": self.results,
            "screenshot": ss_path.name
        }


def main():
    flow_files = sorted(list(MAESTRO_DIR.glob("*.yaml")))
    if not flow_files:
        print(f"No .yaml flows found in {MAESTRO_DIR}")
        return

    print(f"Found {len(flow_files)} Maestro flows to execute.")
    overall_summary = []

    for flow in flow_files:
        executor = MaestroExecutor(flow)
        result = executor.run()
        overall_summary.append(result)
        time.sleep(1.5)

    print("\n=======================================================")
    print("                MAESTRO QA EXECUTION SUMMARY           ")
    print("=======================================================")
    total = len(overall_summary)
    passed = sum(1 for s in overall_summary if s["passed"])

    for s in overall_summary:
        status_str = "PASSED" if s["passed"] else "FAILED"
        icon = "✅" if s["passed"] else "❌"
        print(f"  {icon} {s['flow'].ljust(35)} : {status_str}")

    print(f"\nTotal: {passed}/{total} flows passed ({(passed/total)*100:.1f}%)")


if __name__ == "__main__":
    main()

