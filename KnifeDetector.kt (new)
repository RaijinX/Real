package com.example.knifebot

import android.media.Image
import kotlin.math.cos
import kotlin.math.sin

class KnifeDetector(private val scale: Float) {

    private fun isKnife(img: Image, x: Int, y: Int): Boolean {
        if (x < 0 || y < 0 || x >= img.width || y >= img.height) return false
        val p = img.planes[0]
        val i = y * p.rowStride + x * p.pixelStride
        val b = p.buffer
        val v = ((b.get(i).toInt() and 255) + (b.get(i + 1).toInt() and 255) +
                (b.get(i + 2).toInt() and 255)) / 3
        return if (Settings.knifeIsDark) v < Settings.brightness else v > Settings.brightness
    }

    // The knife lands at the bottom of the target, which is 90 degrees on screen.
    fun gapIsClear(img: Image): Boolean {
        val s = Settings
        val mid = 90 + s.lookaheadDeg
        for (a in (mid - s.gapDeg)..(mid + s.gapDeg) step 2) {
            val rad = Math.toRadians(a.toDouble())
            val x = ((s.centerX + s.radius * cos(rad)) * scale).toInt()
            val y = ((s.centerY + s.radius * sin(rad)) * scale).toInt()
            if (isKnife(img, x, y)) return false
        }
        return true
    }
}
