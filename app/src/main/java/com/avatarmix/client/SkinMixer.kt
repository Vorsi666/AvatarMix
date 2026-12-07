package com.avatarmix.client

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.max
import kotlin.math.min

enum class PartMode(val label: String) {
    MINECRAFT("Minecraft"),
    ROBLOX("Roblox"),
    BLEND("Campur")
}

// rects: [lapisan dasar, lapisan overlay] dalam format x, y, w, h
enum class Part(val label: String, val rects: List<IntArray>) {
    HEAD("Kepala", listOf(intArrayOf(0, 0, 32, 16), intArrayOf(32, 0, 32, 16))),
    TORSO("Badan", listOf(intArrayOf(16, 16, 24, 16), intArrayOf(16, 32, 24, 16))),
    RIGHT_ARM("Tangan Kanan", listOf(intArrayOf(40, 16, 16, 16), intArrayOf(40, 32, 16, 16))),
    LEFT_ARM("Tangan Kiri", listOf(intArrayOf(32, 48, 16, 16), intArrayOf(48, 48, 16, 16))),
    RIGHT_LEG("Kaki Kanan", listOf(intArrayOf(0, 16, 16, 16), intArrayOf(0, 32, 16, 16))),
    LEFT_LEG("Kaki Kiri", listOf(intArrayOf(16, 48, 16, 16), intArrayOf(0, 48, 16, 16)))
}

data class MixConfig(
    val modes: Map<Part, PartMode> = Part.values().associateWith { PartMode.BLEND },
    val strength: Float = 0.6f,
    val faceEnabled: Boolean = true,
    val faceOpacity: Float = 1f,
    val keepOverlays: Boolean = true,
    val slim: Boolean = false
)

object SkinMixer {

    fun defaultSkin(): Bitmap {
        val bmp = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint().apply { isAntiAlias = false; style = Paint.Style.FILL }
        fun fill(x: Int, y: Int, w: Int, h: Int, color: Int) {
            p.color = color
            c.drawRect(x.toFloat(), y.toFloat(), (x + w).toFloat(), (y + h).toFloat(), p)
        }
        val skin = 0xFFC69470.toInt()
        val hair = 0xFF3B2A1A.toInt()
        val shirt = 0xFF00A8A8.toInt()
        val pants = 0xFF3A3A9C.toInt()
        fill(0, 0, 32, 16, skin)
        fill(8, 0, 16, 8, hair)
        fill(8, 8, 8, 2, hair)
        fill(0, 8, 8, 3, hair)
        fill(16, 8, 8, 3, hair)
        fill(24, 8, 8, 3, hair)
        fill(9, 11, 2, 1, 0xFFFFFFFF.toInt())
        fill(13, 11, 2, 1, 0xFFFFFFFF.toInt())
        fill(10, 11, 1, 1, 0xFF4B3F9E.toInt())
        fill(13, 11, 1, 1, 0xFF4B3F9E.toInt())
        fill(10, 13, 4, 1, 0xFF8A5A44.toInt())
        fill(16, 16, 24, 16, shirt)
        fill(40, 16, 16, 16, skin)
        fill(40, 16, 16, 8, shirt)
        fill(32, 48, 16, 16, skin)
        fill(32, 48, 16, 16, skin)
        fill(32, 48, 16, 8, shirt)
        fill(0, 16, 16, 16, pants)
        fill(16, 48, 16, 16, pants)
        return bmp
    }

    private fun copyRect(b: Bitmap, sx: Int, sy: Int, w: Int, h: Int, dx: Int, dy: Int) {
        for (y in 0 until h) for (x in 0 until w) {
            b.setPixel(dx + x, dy + y, b.getPixel(sx + x, sy + y))
        }
    }

    // Ubah skin apa pun (64x32, 128x128, dst) menjadi 64x64
    fun normalize(b: Bitmap): Bitmap {
        val out = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val h = max(1, b.height * 64 / b.width)
        val s = if (b.width != 64) Bitmap.createScaledBitmap(b, 64, h, false) else b
        Canvas(out).drawBitmap(s, 0f, 0f, null)
        if (s.height <= 32) {
            copyRect(out, 0, 16, 16, 16, 16, 48)
            copyRect(out, 40, 16, 16, 16, 32, 48)
        }
        return out
    }

    private fun lum(p: Int): Float =
        (0.299f * Color.red(p) + 0.587f * Color.green(p) + 0.114f * Color.blue(p)) / 255f

    private fun ch(a: Int, b: Int, t: Float): Int = (a + (b - a) * t).toInt().coerceIn(0, 255)

    private fun scaleColor(c: Int, f: Float): Int = Color.rgb(
        (Color.red(c) * f).toInt().coerceIn(0, 255),
        (Color.green(c) * f).toInt().coerceIn(0, 255),
        (Color.blue(c) * f).toInt().coerceIn(0, 255)
    )

    fun mix(base: Bitmap, c: RobloxColors, headshot: Bitmap?, cfg: MixConfig): Bitmap {
        val out = normalize(base)
        val targets = mapOf(
            Part.HEAD to c.head,
            Part.TORSO to c.torso,
            Part.RIGHT_ARM to c.rightArm,
            Part.LEFT_ARM to c.leftArm,
            Part.RIGHT_LEG to c.rightLeg,
            Part.LEFT_LEG to c.leftLeg
        )
        for (part in Part.values()) {
            val mode = cfg.modes[part] ?: PartMode.MINECRAFT
            if (mode == PartMode.MINECRAFT) continue
            val target = targets.getValue(part)
            part.rects.forEachIndexed { idx, r ->
                val overlay = idx == 1
                var sum = 0f
                var n = 0
                for (y in r[1] until r[1] + r[3]) for (x in r[0] until r[0] + r[2]) {
                    val p = out.getPixel(x, y)
                    if (Color.alpha(p) > 0) { sum += lum(p); n++ }
                }
                val avg = if (n > 0) max(sum / n, 0.05f) else 0.5f
                for (y in r[1] until r[1] + r[3]) for (x in r[0] until r[0] + r[2]) {
                    val p = out.getPixel(x, y)
                    val a = Color.alpha(p)
                    val res = when {
                        overlay && a == 0 -> p
                        mode == PartMode.ROBLOX && overlay -> if (cfg.keepOverlays) p else 0
                        mode == PartMode.ROBLOX -> target
                        else -> {
                            val f = (lum(p) / avg).coerceIn(0.55f, 1.45f)
                            val tinted = scaleColor(target, f)
                            val from = if (a == 0) tinted else p
                            Color.argb(
                                if (overlay) a else 255,
                                ch(Color.red(from), Color.red(tinted), cfg.strength),
                                ch(Color.green(from), Color.green(tinted), cfg.strength),
                                ch(Color.blue(from), Color.blue(tinted), cfg.strength)
                            )
                        }
                    }
                    out.setPixel(x, y, res)
                }
            }
        }
        if (cfg.faceEnabled && headshot != null) applyFace(out, headshot, cfg.faceOpacity)
        return out
    }

    // Wajah Roblox asli (headshot resmi) diperkecil jadi 8x8 di muka kepala
    private fun applyFace(out: Bitmap, h: Bitmap, opacity: Float) {
        val side = (min(h.width, h.height) * 0.62f).toInt().coerceAtLeast(8)
        val x0 = ((h.width - side) / 2).coerceIn(0, h.width - side)
        val y0 = ((h.height - side) / 2).coerceIn(0, h.height - side)
        val crop = Bitmap.createBitmap(h, x0, y0, side, side)
        val small = Bitmap.createScaledBitmap(crop, 8, 8, true)
        for (y in 0 until 8) for (x in 0 until 8) {
            val s = small.getPixel(x, y)
            val sa = Color.alpha(s) / 255f * opacity
            if (sa <= 0f) continue
            val d = out.getPixel(8 + x, 8 + y)
            out.setPixel(
                8 + x, 8 + y,
                Color.argb(
                    255,
                    ch(Color.red(d), Color.red(s), sa),
                    ch(Color.green(d), Color.green(s), sa),
                    ch(Color.blue(d), Color.blue(s), sa)
                )
            )
        }
    }

    // Pembesar tajam (tanpa blur) untuk preview
    fun upscale(b: Bitmap, scale: Int): Bitmap =
        Bitmap.createScaledBitmap(b, b.width * scale, b.height * scale, false)

    // Ikon wajah (muka + topi) untuk kartu favorit/riwayat
    fun headIcon(skin: Bitmap, scale: Int): Bitmap {
        val icon = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        val c = Canvas(icon)
        c.drawBitmap(Bitmap.createBitmap(skin, 8, 8, 8, 8), 0f, 0f, null)
        c.drawBitmap(Bitmap.createBitmap(skin, 40, 8, 8, 8), 0f, 0f, null)
        return upscale(icon, scale)
    }
}
