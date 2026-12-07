package com.avatarmix.client

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect

// Format: sx, sy, w, h, dx, dy
object Preview {

    private val FRONT_BASE = listOf(
        intArrayOf(8, 8, 8, 8, 4, 0), intArrayOf(20, 20, 8, 12, 4, 8),
        intArrayOf(44, 20, 4, 12, 0, 8), intArrayOf(36, 52, 4, 12, 12, 8),
        intArrayOf(4, 20, 4, 12, 4, 20), intArrayOf(20, 52, 4, 12, 8, 20)
    )
    private val FRONT_OVER = listOf(
        intArrayOf(40, 8, 8, 8, 4, 0), intArrayOf(20, 36, 8, 12, 4, 8),
        intArrayOf(44, 36, 4, 12, 0, 8), intArrayOf(52, 52, 4, 12, 12, 8),
        intArrayOf(4, 36, 4, 12, 4, 20), intArrayOf(4, 52, 4, 12, 8, 20)
    )
    private val BACK_BASE = listOf(
        intArrayOf(24, 8, 8, 8, 4, 0), intArrayOf(32, 20, 8, 12, 4, 8),
        intArrayOf(52, 20, 4, 12, 12, 8), intArrayOf(44, 52, 4, 12, 0, 8),
        intArrayOf(12, 20, 4, 12, 8, 20), intArrayOf(28, 52, 4, 12, 4, 20)
    )
    private val BACK_OVER = listOf(
        intArrayOf(56, 8, 8, 8, 4, 0), intArrayOf(32, 36, 8, 12, 4, 8),
        intArrayOf(52, 36, 4, 12, 12, 8), intArrayOf(60, 52, 4, 12, 0, 8),
        intArrayOf(12, 36, 4, 12, 8, 20), intArrayOf(12, 52, 4, 12, 4, 20)
    )

    // skin harus 64x64
    fun render(skin: Bitmap, back: Boolean, scale: Int): Bitmap {
        val out = Bitmap.createBitmap(16, 32, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val layers = if (back) listOf(BACK_BASE, BACK_OVER) else listOf(FRONT_BASE, FRONT_OVER)
        for (layer in layers) for (s in layer) {
            c.drawBitmap(
                skin,
                Rect(s[0], s[1], s[0] + s[2], s[1] + s[3]),
                Rect(s[4], s[5], s[4] + s[2], s[5] + s[3]),
                null
            )
        }
        return SkinMixer.upscale(out, scale)
    }
}
