package dev.kyle.mctools.core.badge

import kotlin.math.max
import kotlin.math.min

/** Colors are 0xRRGGBB ints. The HLS maths mirrors Python's colorsys so results match the verified generator. */
object ColorMath {
    fun rgb(r: Int, g: Int, b: Int) = (clamp255(r) shl 16) or (clamp255(g) shl 8) or clamp255(b)
    fun r(c: Int) = (c shr 16) and 255
    fun g(c: Int) = (c shr 8) and 255
    fun b(c: Int) = c and 255
    fun hex(c: Int) = "#%06X".format(c and 0xFFFFFF)
    fun parse(s: String): Int? {
        val t = s.trim().removePrefix("#")
        if (t.length != 6) return null
        return t.toIntOrNull(16)
    }
    private fun clamp255(v: Int) = max(0, min(255, v))
    fun rint(d: Double): Int = Math.rint(d).toInt()
    private fun clamp01(v: Double) = max(0.0, min(1.0, v))
    private fun mod1(x: Double): Double { val m = x % 1.0; return if (m < 0) m + 1.0 else m }

    class Hls(val h: Double, val l: Double, val s: Double)

    fun toHls(c: Int): Hls {
        val r = r(c) / 255.0; val g = g(c) / 255.0; val b = b(c) / 255.0
        val maxc = max(r, max(g, b)); val minc = min(r, min(g, b))
        val sumc = maxc + minc; val rangec = maxc - minc
        val l = sumc / 2.0
        if (minc == maxc) return Hls(0.0, l, 0.0)
        val s = if (l <= 0.5) rangec / sumc else rangec / (2.0 - maxc - minc)
        val rc = (maxc - r) / rangec; val gc = (maxc - g) / rangec; val bc = (maxc - b) / rangec
        val h = when {
            r == maxc -> bc - gc
            g == maxc -> 2.0 + rc - bc
            else -> 4.0 + gc - rc
        }
        return Hls(mod1(h / 6.0), l, s)
    }

    private fun v(m1: Double, m2: Double, hue0: Double): Double {
        val hue = mod1(hue0)
        return when {
            hue < 1.0 / 6.0 -> m1 + (m2 - m1) * hue * 6.0
            hue < 0.5 -> m2
            hue < 2.0 / 3.0 -> m1 + (m2 - m1) * (2.0 / 3.0 - hue) * 6.0
            else -> m1
        }
    }

    fun fromHls(h: Double, l: Double, s: Double): Int {
        if (s == 0.0) { val x = rint(l * 255); return rgb(x, x, x) }
        val m2 = if (l <= 0.5) l * (1.0 + s) else l + s - (l * s)
        val m1 = 2.0 * l - m2
        return rgb(rint(v(m1, m2, h + 1.0 / 3.0) * 255), rint(v(m1, m2, h) * 255), rint(v(m1, m2, h - 1.0 / 3.0) * 255))
    }

    /** Moves a color by hue (turns), lightness (add) and saturation (multiply). */
    fun shift(c: Int, dh: Double, dl: Double, sRatio: Double): Int {
        val x = toHls(c)
        return fromHls(mod1(x.h + dh), clamp01(x.l + dl), clamp01(x.s * sRatio))
    }

    fun lerp(a: Int, b: Int, t: Double) = rgb(
        rint(r(a) + (r(b) - r(a)) * t), rint(g(a) + (g(b) - g(a)) * t), rint(b(a) + (b(b) - b(a)) * t),
    )

    /** Relative luminance (WCAG). */
    fun luminance(c: Int): Double {
        fun f(v: Int): Double { val x = v / 255.0; return if (x <= 0.03928) x / 12.92 else Math.pow((x + 0.055) / 1.055, 2.4) }
        return 0.2126 * f(r(c)) + 0.7152 * f(g(c)) + 0.0722 * f(b(c))
    }
}

/** The five colors of a badge. primary = main fill, secondary = lower/darker fill; the other three are the frame. */
data class BadgePalette(val primary: Int, val secondary: Int, val light: Int, val dark: Int, val outline: Int) {
    companion object {
        /** The exact purple of adept.png. */
        val ADEPT = BadgePalette(BadgeData.PRIMARY, BadgeData.SECONDARY, BadgeData.LIGHT, BadgeData.DARK, BadgeData.OUTLINE)

        // Measured from adept.png: how each frame shade relates to the base colors (hue turns, lightness add, saturation ratio).
        private const val L_DH = 0.05413557213930342; private const val L_DL = 0.09607843137254912; private const val L_DS = 1.2359223300970879
        private const val S_DH = -0.0014030612244898544; private const val S_DL = -0.11764705882352933; private const val S_DS = 0.8783018867924528
        private const val D_DH = -0.013500784929356469; private const val D_DL = -0.20196078431372555; private const val D_DS = 0.7210884353741497
        private const val O_DH = -0.013180272108843538; private const val O_DL = -0.4274509803921569; private const val O_DS = 0.6489795918367347

        fun autoSecondary(primary: Int) = ColorMath.shift(primary, S_DH, S_DL, S_DS)
        fun autoLight(primary: Int) = ColorMath.shift(primary, L_DH, L_DL, L_DS)
        fun autoDark(secondary: Int) = ColorMath.shift(secondary, D_DH, D_DL, D_DS)
        fun autoOutline(secondary: Int) = ColorMath.shift(secondary, O_DH, O_DL, O_DS)

        /** Everything derived from one base color, the way the original badge maker does it. */
        fun fromPrimary(primary: Int): BadgePalette = fromPrimarySecondary(primary, autoSecondary(primary))

        /** Frame shades derived from your primary and secondary colors. */
        fun fromPrimarySecondary(primary: Int, secondary: Int) =
            BadgePalette(primary, secondary, autoLight(primary), autoDark(secondary), autoOutline(secondary))

        /** The 'normal/vivid/soft/...' families: the Adept purple moved to [hue] degrees. */
        fun style(hue: Double, sat: Double = 1.0, light: Double = 0.0): BadgePalette {
            fun f(c: Int): Int {
                val x = ColorMath.toHls(c)
                var h = (x.h + (hue - 252.8) / 360.0) % 1.0; if (h < 0) h += 1.0
                val l = Math.min(0.92, Math.max(0.04, x.l + light)); val s = Math.min(1.0, x.s * sat)
                return ColorMath.fromHls(h, l, s)
            }
            return BadgePalette(f(BadgeData.PRIMARY), f(BadgeData.SECONDARY), f(BadgeData.LIGHT), f(BadgeData.DARK), f(BadgeData.OUTLINE))
        }
    }
}
