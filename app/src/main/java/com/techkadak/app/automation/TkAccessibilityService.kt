package com.techkadak.app.automation

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.content.Intent
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Optional, user-enabled accessibility service powering the AI automation
 * engine. Nothing runs until the user enables it in system settings and
 * explicitly approves an action.
 */
class TkAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: TkAccessibilityService? = null
            private set

        @Volatile
        var lastAction: String = ""

        fun isRunning(): Boolean = instance != null

        fun openSettings(context: Context) {
            context.startActivity(
                Intent("android.settings.ACCESSIBILITY_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Currently passive; actions run on demand via executeAction().
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        if (instance === this) instance = null
        super.onDestroy()
    }

    /** Perform a high-level action. Returns human-readable result. */
    fun executeAction(action: String, arg: String): String {
        lastAction = "action=$action arg=$arg"
        return try {
            when (action) {
                "back" -> {
                    if (performGlobalAction(GLOBAL_ACTION_BACK)) "Back pressed" else "Back unavailable"
                }
                "home" -> {
                    if (performGlobalAction(GLOBAL_ACTION_HOME)) "Home opened" else "Home unavailable"
                }
                "recent" -> {
                    if (performGlobalAction(GLOBAL_ACTION_RECENTS)) "Recents opened" else "Recents unavailable"
                }
                "notifications" -> {
                    if (performGlobalAction(GLOBAL_ACTION_NOTIFICATIONS)) "Notifications opened" else "Blocked on this device"
                }
                "scroll_down" -> scroll(true)
                "scroll_up" -> scroll(false)
                "click" -> clickNodeWithText(arg)
                "type" -> typeText(arg)
                else -> "Unknown action: $action"
            }
        } catch (e: Exception) {
            "Automation error: ${e.message}"
        }
    }

    private fun root(): AccessibilityNodeInfo? = rootInActiveWindow

    private fun scroll(down: Boolean): String {
        val root = root() ?: return "No active window"
        val list = root.findAccessibilityNodeInfosByViewId("android:id/list") ?: emptyList()
        val target = list.firstOrNull() ?: root
        val action = if (down) AccessibilityNodeInfo.ACTION_SCROLL_FORWARD else AccessibilityNodeInfo.ACTION_SCROLL_BACKWARD
        return if (target.performAction(action)) (if (down) "Scrolled down" else "Scrolled up")
        else "Cannot scroll here"
    }

    private fun clickNodeWithText(text: String): String {
        val root = root() ?: return "No active window"
        val nodes = root.findAccessibilityNodeInfosByText(text)
        val node = nodes.firstOrNull { it.isClickable } ?: nodes.firstOrNull() ?: return "Could not find \"$text\""
        val clicked = node.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        return if (clicked) "Tapped \"${node.text ?: text}\"" else "Element found but not clickable"
    }

    private fun typeText(text: String): String {
        val root = root() ?: return "No active window"
        val nodes = root.findAccessibilityNodeInfosByViewId("android:id/edit") ?: emptyList()
        val edit = nodes.firstOrNull() ?: root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return "No text field focused"
        val ok = edit.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, android.os.Bundle().apply { putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text) })
        return if (ok) "Typed text" else "Could not type"
    }

    /** Swipe gesture fallback for fields that do not expose scroll actions. */
    fun swipeDown() {
        val bounds = rootInActiveWindow?.let {
            val n = it.findFocus(AccessibilityNodeInfo.FOCUS_INPUT) ?: return
            val r = android.graphics.Rect(); n.getBoundsInScreen(r); r
        } ?: return
        val path = Path().apply {
            moveTo(bounds.centerX().toFloat(), bounds.top.toFloat())
            lineTo(bounds.centerX().toFloat(), (bounds.top + bounds.height() * 0.7f).toFloat())
        }
        dispatchGesture(GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 300)).build(), null, null)
    }
}
