package com.astra.agent.device.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import org.json.JSONArray
import org.json.JSONObject

class AstraAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Accessibility telemetry observer
    }

    override fun onInterrupt() {
        // Interrupted by OS
    }

    override fun onDestroy() {
        super.onDestroy()
        if (instance == this) {
            instance = null
        }
    }

    fun readScreenHierarchy(filterText: String? = null): JSONObject {
        val root = rootInActiveWindow ?: return JSONObject().apply {
            put("error", "NO_ACTIVE_WINDOW")
            put("nodes_count", 0)
        }

        val result = JSONObject()
        val nodesArray = JSONArray()
        val rect = Rect()

        fun traverse(node: AccessibilityNodeInfo?) {
            if (node == null) return

            val nodeJson = JSONObject()
            nodeJson.put("class", node.className?.toString() ?: "")
            nodeJson.put("id", node.viewIdResourceName ?: "")

            // SECURITY BOUNDARY: Redact password and sensitive credential fields
            if (node.isPassword) {
                nodeJson.put("text", "[PROTECTED_PASSWORD_FIELD]")
                nodeJson.put("is_protected", true)
            } else {
                val rawText = node.text?.toString() ?: ""
                val desc = node.contentDescription?.toString() ?: ""
                nodeJson.put("text", rawText)
                if (desc.isNotEmpty()) {
                    nodeJson.put("content_desc", desc)
                }
            }

            nodeJson.put("clickable", node.isClickable)
            nodeJson.put("editable", node.isEditable)

            node.getBoundsInScreen(rect)
            nodeJson.put("bounds", "[${rect.left},${rect.top},${rect.right},${rect.bottom}]")

            // Filter if requested
            val textToMatch = node.text?.toString() ?: node.contentDescription?.toString() ?: ""
            if (filterText.isNullOrEmpty() || textToMatch.contains(filterText, ignoreCase = true)) {
                nodesArray.put(nodeJson)
            }

            for (i in 0 until node.childCount) {
                traverse(node.getChild(i))
            }
        }

        traverse(root)
        result.put("package", root.packageName?.toString() ?: "")
        result.put("nodes_count", nodesArray.length())
        result.put("nodes", nodesArray)
        return result
    }

    fun tapElement(
        targetText: String? = null,
        targetId: String? = null,
        x: Float? = null,
        y: Float? = null,
        callback: (Boolean, String?) -> Unit
    ) {
        // Coordinate-based tap via dispatchGesture
        if (x != null && y != null) {
            val path = Path().apply {
                moveTo(x, y)
            }
            val stroke = GestureDescription.StrokeDescription(path, 0, 80)
            val gesture = GestureDescription.Builder().addStroke(stroke).build()

            dispatchGesture(gesture, object : GestureResultCallback() {
                override fun onCompleted(gestureDescription: GestureDescription?) {
                    callback(true, "Tap gesture executed at ($x, $y)")
                }

                override fun onCancelled(gestureDescription: GestureDescription?) {
                    callback(false, "Tap gesture cancelled by system")
                }
            }, null)
            return
        }

        // Node-based tap
        val root = rootInActiveWindow
        if (root == null) {
            callback(false, "No active window available to tap")
            return
        }

        val matchingNodes = when {
            !targetId.isNullOrEmpty() -> root.findAccessibilityNodeInfosByViewId(targetId)
            !targetText.isNullOrEmpty() -> root.findAccessibilityNodeInfosByText(targetText)
            else -> emptyList()
        }

        val target = matchingNodes.firstOrNull { it.isClickable } ?: matchingNodes.firstOrNull()
        if (target != null) {
            // SECURITY CHECK: Do not auto-tap biometric prompt or wallet secret screens
            if (target.isPassword) {
                callback(false, "Action blocked: Interacting with password/biometric nodes is prohibited")
                return
            }

            val clicked = target.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            if (clicked) {
                callback(true, "Element tapped successfully")
            } else {
                // Try parent if target itself isn't clickable
                val parent = target.parent
                val parentClicked = parent?.performAction(AccessibilityNodeInfo.ACTION_CLICK) ?: false
                if (parentClicked) {
                    callback(true, "Element parent tapped successfully")
                } else {
                    callback(false, "performAction(ACTION_CLICK) returned false")
                }
            }
        } else {
            callback(false, "Element matching criteria not found on screen")
        }
    }

    fun typeText(targetId: String?, text: String): Pair<Boolean, String?> {
        val root = rootInActiveWindow ?: return Pair(false, "No active window to type into")

        val target = if (!targetId.isNullOrEmpty()) {
            root.findAccessibilityNodeInfosByViewId(targetId).firstOrNull()
        } else {
            root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)
        }

        if (target == null) {
            return Pair(false, "No focused editable element found")
        }

        // SECURITY CHECK: Never type into password fields automatically
        if (target.isPassword) {
            return Pair(false, "Action blocked: Automatic typing into password fields is prohibited by security policy")
        }

        val args = Bundle().apply {
            putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
        }
        val set = target.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        return if (set) Pair(true, "Text entered successfully") else Pair(false, "Failed to enter text")
    }

    fun performSwipe(
        startX: Float,
        startY: Float,
        endX: Float,
        endY: Float,
        durationMs: Long = 300,
        callback: (Boolean, String?) -> Unit
    ) {
        val path = Path().apply {
            moveTo(startX, startY)
            lineTo(endX, endY)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()

        dispatchGesture(gesture, object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                callback(true, "Swipe gesture completed")
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                callback(false, "Swipe gesture cancelled by system")
            }
        }, null)
    }

    companion object {
        var instance: AstraAccessibilityService? = null
            private set

        fun isConnected(): Boolean = instance != null
    }
}
