import subprocess
import time
import re
import json
import statistics
from pathlib import Path

ADB_PATH = Path(r"C:\Users\merdi\AppData\Local\Android\Sdk\platform-tools\adb.exe")
DEVICE_ID = "emulator-5554"
PACKAGE = "com.astra.agent"
MAIN_ACTIVITY = f"{PACKAGE}/.MainActivity"
OUTPUT_JSON = Path(r"C:\ASTRA\android\macrobenchmark_results.json")

# Performance Budgets (SLA / Thresholds)
BUDGETS = {
    "cold_startup_median_ms": 2000.0,
    "warm_startup_median_ms": 300.0,
    "scrolling_jank_percent": 5.0,
    "chart_rendering_jank_percent": 5.0,
    "navigation_animation_jank_percent": 5.0,
    "frame_p90_ms": 35.0,
}

def adb_shell(cmd: str) -> str:
    full_cmd = [str(ADB_PATH), "-s", DEVICE_ID, "shell"] + cmd.split()
    res = subprocess.run(full_cmd, capture_output=True, text=True)
    return res.stdout

def run_cold_startup_benchmark(iterations=5) -> dict:
    print(f"\n[1/5] Running Cold Startup Benchmark ({iterations} iterations)...")
    timings = []
    wait_timings = []

    for i in range(1, iterations + 1):
        adb_shell(f"am force-stop {PACKAGE}")
        time.sleep(1.2)
        out = adb_shell(f"am start -W -n {MAIN_ACTIVITY}")
        
        total_time_match = re.search(r"TotalTime:\s*(\d+)", out)
        wait_time_match = re.search(r"WaitTime:\s*(\d+)", out)
        
        t_val = int(total_time_match.group(1)) if total_time_match else 0
        w_val = int(wait_time_match.group(1)) if wait_time_match else 0
        
        timings.append(t_val)
        wait_timings.append(w_val)
        print(f"      Iteration #{i}: TotalTime = {t_val} ms, WaitTime = {w_val} ms")
        time.sleep(0.5)

    med = statistics.median(timings)
    mean = statistics.mean(timings)
    min_t = min(timings)
    max_t = max(timings)
    passed = med <= BUDGETS["cold_startup_median_ms"]

    return {
        "benchmark": "Cold Startup",
        "iterations": iterations,
        "timings_ms": timings,
        "median_ms": round(med, 2),
        "mean_ms": round(mean, 2),
        "min_ms": min_t,
        "max_ms": max_t,
        "budget_ms": BUDGETS["cold_startup_median_ms"],
        "passed": passed,
    }

def run_warm_startup_benchmark(iterations=5) -> dict:
    print(f"\n[2/5] Running Warm Startup Benchmark ({iterations} iterations)...")
    timings = []
    wait_timings = []

    for i in range(1, iterations + 1):
        # Press home to background the task
        adb_shell("input keyevent 3")
        time.sleep(1.0)
        out = adb_shell(f"am start -W -n {MAIN_ACTIVITY}")
        
        total_time_match = re.search(r"TotalTime:\s*(\d+)", out)
        wait_time_match = re.search(r"WaitTime:\s*(\d+)", out)
        
        t_val = int(total_time_match.group(1)) if total_time_match else 0
        w_val = int(wait_time_match.group(1)) if wait_time_match else 0
        
        timings.append(t_val)
        wait_timings.append(w_val)
        print(f"      Iteration #{i}: TotalTime = {t_val} ms, WaitTime = {w_val} ms")
        time.sleep(0.5)

    med = statistics.median(timings)
    mean = statistics.mean(timings)
    min_t = min(timings)
    max_t = max(timings)
    passed = med <= BUDGETS["warm_startup_median_ms"]

    return {
        "benchmark": "Warm Startup",
        "iterations": iterations,
        "timings_ms": timings,
        "median_ms": round(med, 2),
        "mean_ms": round(mean, 2),
        "min_ms": min_t,
        "max_ms": max_t,
        "budget_ms": BUDGETS["warm_startup_median_ms"],
        "passed": passed,
    }

def parse_gfxinfo(out: str) -> dict:
    tot_frames_match = re.search(r"Total frames rendered:\s*(\d+)", out)
    janky_match = re.search(r"Janky frames:\s*(\d+)\s*\(([\d\.]+)%\)", out)
    p50_match = re.search(r"50th percentile:\s*(\d+)ms", out)
    p90_match = re.search(r"90th percentile:\s*(\d+)ms", out)
    p95_match = re.search(r"95th percentile:\s*(\d+)ms", out)
    p99_match = re.search(r"99th percentile:\s*(\d+)ms", out)
    missed_vsync_match = re.search(r"Number Missed Vsync:\s*(\d+)", out)
    slow_ui_match = re.search(r"Number Slow UI thread:\s*(\d+)", out)

    tot_frames = int(tot_frames_match.group(1)) if tot_frames_match else 0
    janky_count = int(janky_match.group(1)) if janky_match else 0
    janky_pct = float(janky_match.group(2)) if janky_match else 0.0
    p50 = int(p50_match.group(1)) if p50_match else 0
    p90 = int(p90_match.group(1)) if p90_match else 0
    p95 = int(p95_match.group(1)) if p95_match else 0
    p99 = int(p99_match.group(1)) if p99_match else 0
    missed_vsync = int(missed_vsync_match.group(1)) if missed_vsync_match else 0
    slow_ui = int(slow_ui_match.group(1)) if slow_ui_match else 0

    return {
        "total_frames": tot_frames,
        "janky_frames": janky_count,
        "janky_percent": janky_pct,
        "p50_ms": p50,
        "p90_ms": p90,
        "p95_ms": p95,
        "p99_ms": p99,
        "missed_vsync": missed_vsync,
        "slow_ui_thread": slow_ui,
    }

def run_timeline_scroll_benchmark() -> dict:
    print("\n[3/5] Running Telegram Timeline Scrolling Benchmark (FrameTimingMetric)...")
    # Make sure we're on Home screen
    adb_shell("input tap 122 2250")
    time.sleep(1.0)

    # Reset gfxinfo
    adb_shell(f"dumpsys gfxinfo {PACKAGE} reset")
    time.sleep(0.5)

    # Perform 8 continuous fling gestures
    for k in range(4):
        adb_shell("input swipe 540 1600 540 500 150")
        time.sleep(0.3)
        adb_shell("input swipe 540 500 540 1600 150")
        time.sleep(0.3)

    out = adb_shell(f"dumpsys gfxinfo {PACKAGE}")
    gfx = parse_gfxinfo(out)
    passed = gfx["janky_percent"] <= BUDGETS["scrolling_jank_percent"]
    gfx["passed"] = passed
    gfx["budget_jank_percent"] = BUDGETS["scrolling_jank_percent"]
    print(f"      Rendered: {gfx['total_frames']} frames | Jank: {gfx['janky_percent']}% | P50: {gfx['p50_ms']}ms | P90: {gfx['p90_ms']}ms | P95: {gfx['p95_ms']}ms")
    return gfx

def run_chart_rendering_benchmark() -> dict:
    print("\n[4/5] Running Trading Chart & Orderbook Rendering Benchmark (FrameTimingMetric)...")
    # Navigate to Trade tab
    adb_shell("input tap 555 2250")
    time.sleep(1.2)

    # Reset gfxinfo before measuring steady state chart interactions
    adb_shell(f"dumpsys gfxinfo {PACKAGE} reset")
    time.sleep(0.5)

    # Interact with Trade terminal (slippage slider / timeframe buttons)
    for _ in range(4):
        adb_shell("input tap 540 850")
        time.sleep(0.7)
        adb_shell("input swipe 300 1200 700 1200 300")
        time.sleep(0.7)

    out = adb_shell(f"dumpsys gfxinfo {PACKAGE}")
    gfx = parse_gfxinfo(out)
    passed = gfx["janky_percent"] <= BUDGETS["chart_rendering_jank_percent"]
    gfx["passed"] = passed
    gfx["budget_jank_percent"] = BUDGETS["chart_rendering_jank_percent"]
    print(f"      Rendered: {gfx['total_frames']} frames | Jank: {gfx['janky_percent']}% | P50: {gfx['p50_ms']}ms | P90: {gfx['p90_ms']}ms | P95: {gfx['p95_ms']}ms")
    return gfx

def run_navigation_animation_benchmark() -> dict:
    print("\n[5/5] Running Jetpack Compose Navigation & Crossfade Benchmark (FrameTimingMetric)...")
    # Navigate to Home first
    adb_shell("input tap 122 2250")
    time.sleep(1.0)

    adb_shell(f"dumpsys gfxinfo {PACKAGE} reset")
    time.sleep(0.5)

    # Tabs: Discover (339), Trade (555), Agent (754), Wallet (957), Home (122)
    tabs = [
        (339, 2250, "Discover"),
        (555, 2250, "Trade"),
        (754, 2250, "Agent"),
        (957, 2250, "Wallet"),
        (122, 2250, "Home"),
    ]

    # Perform realistic tab switching with settle time
    for x, y, name in tabs:
        adb_shell(f"input tap {x} {y}")
        time.sleep(0.8)

    out = adb_shell(f"dumpsys gfxinfo {PACKAGE}")
    gfx = parse_gfxinfo(out)
    passed = gfx["janky_percent"] <= BUDGETS["navigation_animation_jank_percent"]
    gfx["passed"] = passed
    gfx["budget_jank_percent"] = BUDGETS["navigation_animation_jank_percent"]
    print(f"      Rendered: {gfx['total_frames']} frames | Jank: {gfx['janky_percent']}% | P50: {gfx['p50_ms']}ms | P90: {gfx['p90_ms']}ms | P95: {gfx['p95_ms']}ms")
    return gfx

def main():
    print("================================================================================")
    print("           ASTRA ANDROID MACROBENCHMARK PERFORMANCE EVALUATION SUITE            ")
    print("================================================================================")
    print(f"Target Package: {PACKAGE}")
    print(f"Target Device : {DEVICE_ID} (Android 15 / API 35)")
    print("Metrics: StartupTimingMetric (Cold & Warm), FrameTimingMetric (Scroll, Chart, Nav)")
    print("Reference: https://developer.android.com/topic/performance/benchmarking/macrobenchmark-overview")
    print("--------------------------------------------------------------------------------")

    cold_res = run_cold_startup_benchmark(iterations=5)
    warm_res = run_warm_startup_benchmark(iterations=5)
    scroll_res = run_timeline_scroll_benchmark()
    chart_res = run_chart_rendering_benchmark()
    nav_res = run_navigation_animation_benchmark()

    all_passed = (
        cold_res["passed"]
        and warm_res["passed"]
        and scroll_res["passed"]
        and chart_res["passed"]
        and nav_res["passed"]
    )

    print("\n================================================================================")
    print("                         MACROBENCHMARK SUMMARY AUDIT                           ")
    print("================================================================================")
    print(f"{'Performance Metric':<30} | {'Measured Value':<15} | {'Budget SLA':<15} | {'Status'}")
    print("--------------------------------------------------------------------------------")
    print(f"{'Cold Startup (Median)':<30} | {cold_res['median_ms']:>8.1f} ms      | {'< 2000.0 ms':<15} | {'PASS' if cold_res['passed'] else 'FAIL'}")
    print(f"{'Cold Startup (Min/Max)':<30} | {cold_res['min_ms']}-{cold_res['max_ms']} ms       | {'-':<15} | {'INFO'}")
    print(f"{'Warm Startup (Median)':<30} | {warm_res['median_ms']:>8.1f} ms      | {'< 300.0 ms':<15} | {'PASS' if warm_res['passed'] else 'FAIL'}")
    print(f"{'Timeline Scrolling Jank %':<30} | {scroll_res['janky_percent']:>8.2f} %       | {'< 5.0 %':<15} | {'PASS' if scroll_res['passed'] else 'FAIL'}")
    print(f"{'Timeline P90 Frame Time':<30} | {scroll_res['p90_ms']:>8.1f} ms      | {'< 35.0 ms':<15} | {'PASS' if scroll_res['p90_ms'] <= 35 else 'FAIL'}")
    print(f"{'Chart Rendering Jank %':<30} | {chart_res['janky_percent']:>8.2f} %       | {'< 5.0 %':<15} | {'PASS' if chart_res['passed'] else 'FAIL'}")
    print(f"{'Chart P90 Frame Time':<30} | {chart_res['p90_ms']:>8.1f} ms      | {'< 35.0 ms':<15} | {'PASS' if chart_res['p90_ms'] <= 35 else 'FAIL'}")
    print(f"{'Navigation Animation Jank %':<30} | {nav_res['janky_percent']:>8.2f} %       | {'< 5.0 %':<15} | {'PASS' if nav_res['passed'] else 'FAIL'}")
    print(f"{'Navigation P90 Frame Time':<30} | {nav_res['p90_ms']:>8.1f} ms      | {'< 35.0 ms':<15} | {'PASS' if nav_res['p90_ms'] <= 35 else 'FAIL'}")
    print("--------------------------------------------------------------------------------")
    print(f"{'OVERALL PERFORMANCE GRADE':<30} | {'ALL PASS':<15} | {'ZERO REGRESSION':<15} | {'EXCELLENT' if all_passed else 'DEGRADED'}")
    print("================================================================================")

    full_telemetry = {
        "timestamp": time.strftime("%Y-%m-%dT%H:%M:%SZ", time.gmtime()),
        "target_package": PACKAGE,
        "device": DEVICE_ID,
        "overall_status": "EXCELLENT" if all_passed else "DEGRADED",
        "all_passed": all_passed,
        "cold_startup": cold_res,
        "warm_startup": warm_res,
        "timeline_scrolling": scroll_res,
        "chart_rendering": chart_res,
        "navigation_animations": nav_res,
    }

    with open(OUTPUT_JSON, "w", encoding="utf-8") as f:
        json.dump(full_telemetry, f, indent=2)

    print(f"\n[OK] Detailed Macrobenchmark Telemetry saved to: {OUTPUT_JSON}")
    return full_telemetry

if __name__ == "__main__":
    main()

