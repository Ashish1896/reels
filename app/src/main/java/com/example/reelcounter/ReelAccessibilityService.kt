package com.example.reelcounter

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ReelAccessibilityService : AccessibilityService() {

    private var lastInstagramSignature: String = ""
    private var lastYouTubeSignature: String = ""
    private var lastCountTime: Long = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val packageName = event.packageName?.toString() ?: return

        val currentTime = System.currentTimeMillis()
        if (currentTime - lastCountTime < 1200) return // Throttle rapid scroll events

        val rootNode = rootInActiveWindow ?: return

        when (packageName) {
            "com.instagram.android" -> processInstagram(rootNode, currentTime)
            "com.google.android.youtube" -> processYouTube(rootNode, currentTime)
        }
    }

    private fun processInstagram(rootNode: AccessibilityNodeInfo, currentTime: Long) {
        val signature = extractNodeSignature(rootNode)
        if (signature.isNotEmpty() && signature != lastInstagramSignature) {
            lastInstagramSignature = signature
            lastCountTime = currentTime
            DataManager.incrementInstagramCount(this)
            OverlayService.show(this, DataManager.getTotalTodayCount())
        }
    }

    private fun processYouTube(rootNode: AccessibilityNodeInfo, currentTime: Long) {
        val signature = extractNodeSignature(rootNode)
        if (signature.isNotEmpty() && signature != lastYouTubeSignature) {
            lastYouTubeSignature = signature
            lastCountTime = currentTime
            DataManager.incrementYouTubeCount(this)
            OverlayService.show(this, DataManager.getTotalTodayCount())
        }
    }

    private fun extractNodeSignature(node: AccessibilityNodeInfo): String {
        val builder = StringBuilder()
        collectText(node, builder, 0)
        return builder.toString().hashCode().toString()
    }

    private fun collectText(node: AccessibilityNodeInfo?, builder: StringBuilder, depth: Int) {
        if (node == null || depth > 10) return
        val text = node.text
        if (!text.isNullOrEmpty()) {
            val s = text.toString().trim()
            if (s.length > 3 && !s.contains("LIKE", true) && !s.contains("COMMENT", true)) {
                builder.append(s).append("|")
            }
        }
        for (i in 0 until node.childCount) {
            collectText(node.getChild(i), builder, depth + 1)
        }
    }

    override fun onInterrupt() {}
}
