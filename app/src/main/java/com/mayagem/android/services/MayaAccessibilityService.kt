package com.mayagem.android.services

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class MayaAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Tracks active window changes for Maya screen reading & automation
    }

    override fun onInterrupt() {}

    override fun onDestroy() {
        super.onDestroy()
        if (instance === this) instance = null
    }

    fun dumpVisibleText(): List<String> {
        val root = rootInActiveWindow ?: return emptyList()
        val out = mutableListOf<String>()
        collectText(root, out)
        return out
    }

    fun clickNodeByText(target: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val matches = root.findAccessibilityNodeInfosByText(target)
        for (node in matches) {
            if (clickNodeOrParent(node)) return true
        }
        return false
    }

    fun clickNodeByResourceIdContains(idFragment: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            val vid = node.viewIdResourceName?.lowercase().orEmpty()
            if (vid.contains(idFragment.lowercase())) {
                if (clickNodeOrParent(node)) return true
                val rect = Rect()
                node.getBoundsInScreen(rect)
                if (!rect.isEmpty) {
                    return tapAt(rect.exactCenterX(), rect.exactCenterY())
                }
            }
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }
        return false
    }

    fun setTextInEditable(text: String): Boolean {
        val root = rootInActiveWindow ?: return false
        val queue = ArrayDeque<AccessibilityNodeInfo>()
        queue.add(root)
        while (queue.isNotEmpty()) {
            val node = queue.removeFirst()
            if (node.isEditable) {
                val args = Bundle().apply {
                    putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
                }
                if (node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)) return true
            }
            for (i in 0 until node.childCount) {
                node.getChild(i)?.let { queue.add(it) }
            }
        }
        return false
    }

    fun tapAt(x: Float, y: Float, durationMs: Long = 60L): Boolean {
        val path = Path().apply { moveTo(x, y) }
        val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return dispatchGesture(gesture, null, null)
    }

    fun swipe(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long = 320L): Boolean {
        val path = Path().apply {
            moveTo(x1, y1)
            lineTo(x2, y2)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, durationMs)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return dispatchGesture(gesture, null, null)
    }

    fun swipeUpNextReel(): Boolean {
        val dm = resources.displayMetrics
        val cx = dm.widthPixels * 0.5f
        return swipe(cx, dm.heightPixels * 0.78f, cx, dm.heightPixels * 0.22f, 280L)
    }

    fun swipeDownPrev(): Boolean {
        val dm = resources.displayMetrics
        val cx = dm.widthPixels * 0.5f
        return swipe(cx, dm.heightPixels * 0.28f, cx, dm.heightPixels * 0.78f, 280L)
    }

    /**
     * Draws a 3x3 lock-screen pattern (dots numbered 1..9) using calibrated Y offset & grid size.
     */
    fun drawPatternOnLockScreen(
        patternDigits: String,
        yOffsetFraction: Float,
        sizeFraction: Float,
        speedPerSegmentMs: Int
    ): Boolean {
        val dots = patternDigits.filter { it in '1'..'9' }.map { it - '1' }
        if (dots.size < 2) return false

        val dm = resources.displayMetrics
        val w = dm.widthPixels.toFloat()
        val h = dm.heightPixels.toFloat()
        val cx = w / 2f
        val cy = h * (0.32f + yOffsetFraction * 0.42f)
        val spacing = minOf(w, h) * (0.14f + sizeFraction * 0.16f)

        fun dotCenter(idx: Int): Pair<Float, Float> {
            val row = (idx / 3) - 1
            val col = (idx % 3) - 1
            return (cx + col * spacing) to (cy + row * spacing)
        }

        val path = Path()
        val (sx, sy) = dotCenter(dots.first())
        path.moveTo(sx, sy)
        for (i in 1 until dots.size) {
            val (px, py) = dotCenter(dots[i])
            path.lineTo(px, py)
        }

        val totalDuration = (dots.size - 1) * speedPerSegmentMs.toLong().coerceIn(80L, 400L)
        val stroke = GestureDescription.StrokeDescription(path, 0L, totalDuration)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        return dispatchGesture(gesture, null, null)
    }

    private fun clickNodeOrParent(node: AccessibilityNodeInfo): Boolean {
        var cur: AccessibilityNodeInfo? = node
        while (cur != null) {
            if (cur.isClickable) {
                return cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
            cur = cur.parent
        }
        return false
    }

    private fun collectText(node: AccessibilityNodeInfo?, out: MutableList<String>) {
        if (node == null) return
        node.text?.toString()?.takeIf { it.isNotBlank() }?.let { out.add(it) }
        node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let { out.add(it) }
        for (i in 0 until node.childCount) {
            collectText(node.getChild(i), out)
        }
    }

    companion object {
        @Volatile
        var instance: MayaAccessibilityService? = null
            private set

        fun isRunning(): Boolean = instance != null
    }
}
