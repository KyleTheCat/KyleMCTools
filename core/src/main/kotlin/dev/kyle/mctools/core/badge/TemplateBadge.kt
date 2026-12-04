package dev.kyle.mctools.core.badge

import java.util.Base64
import java.util.zip.Inflater

/** One template picture, kept whole. Its two ends and two fill columns are what gets stretched when the text changes. */
class ArtDef(
    val id: String, val family: String, val word: String, val w: Int, val h: Int, val capL: Int, val capR: Int,
    val fillColLeft: Int, val fillColRight: Int, val pad: Int,
    val tw: Int, val th: Int, val gap: Int, val ty: Int, val top: Int, val bottom: Int, val shadow: Int,
    val baseHue: Double, private val data: String,
) {
    private val bytes: ByteArray by lazy {
        val raw = Base64.getDecoder().decode(data)
        val inf = Inflater(); inf.setInput(raw)
        val out = java.io.ByteArrayOutputStream(); val buf = ByteArray(4096)
        while (!inf.finished()) { val n = inf.inflate(buf); if (n == 0 && (inf.needsInput() || inf.needsDictionary())) break; out.write(buf, 0, n) }
        inf.end(); out.toByteArray()
    }

    /** The picture exactly as it was made (ARGB). */
    fun px(x: Int, y: Int): Int {
        val o = (y * w + x) * 4
        return ((bytes[o + 3].toInt() and 255) shl 24) or ((bytes[o].toInt() and 255) shl 16) or ((bytes[o + 1].toInt() and 255) shl 8) or (bytes[o + 2].toInt() and 255)
    }

    fun left(x: Int, y: Int) = px(x, y)
    fun right(x: Int, y: Int) = px(w - capR + x, y)
    fun fillLeft(y: Int) = px(fillColLeft, y)
    fun fillRight(y: Int) = px(fillColRight, y)
}

/** A badge made from a template. Colors are 0xRRGGBB, [hueShift] in degrees. */
data class TemplateSpec(
    val art: String,
    val text: String = "RANK",
    val hueShift: Double = 0.0,
    val saturation: Double = 1.0,
    val lightness: Double = 0.0,
    /** null = the template's own text colors (recolored with the badge). */
    val textTop: Int? = null,
    val textBottom: Int? = null,
    val shadow: Boolean = true,
    val shadowColor: Int? = null,
) {
    fun cleanText(): String = text.uppercase().filter { it in BadgeData.CHARS }.take(TemplateRenderer.MAX_LETTERS)
    fun pixels(): PixelBadge = TemplateRenderer.render(this)
}

object TemplateRenderer {
    const val MAX_LETTERS = 14
    private val byId: Map<String, ArtDef> by lazy { TemplateData.ARTS.associateBy { it.id } }

    fun art(id: String): ArtDef = byId[id] ?: TemplateData.ARTS.first()

    private fun mod1(x: Double): Double { val m = x % 1.0; return if (m < 0) m + 1.0 else m }

    private fun recolor(rgb: Int, dh: Double, sat: Double, light: Double): Int {
        if (dh == 0.0 && sat == 1.0 && light == 0.0) return rgb
        val x = ColorMath.toHls(rgb)
        val h = if (x.s >= 0.10) mod1(x.h + dh / 360.0) else x.h
        return ColorMath.fromHls(h, (x.l + light).coerceIn(0.0, 1.0), (x.s * sat).coerceIn(0.0, 1.0))
    }

    private fun lerpArgb(a: Int, b: Int, t: Double): Int {
        val aa = a ushr 24; val ba = b ushr 24
        if (aa == 0 || ba == 0) return if (t < 0.5) a else b
        fun ch(s: Int) = ColorMath.rint(((a shr s) and 255) + (((b shr s) and 255) - ((a shr s) and 255)) * t)
        return (ch(24) shl 24) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
    }

    fun render(spec: TemplateSpec): PixelBadge {
        val a = art(spec.art)
        val text = spec.cleanText()
        fun tint0(argb: Int): Int {
            if ((argb ushr 24) == 0) return 0
            return (argb and (0xFF shl 24)) or recolor(argb and 0xFFFFFF, spec.hueShift, spec.saturation, spec.lightness)
        }
        // the template's own word with its own look: the picture exactly as you sent it
        if (text == a.word && spec.textTop == null && spec.textBottom == null && spec.shadow && spec.shadowColor == null) {
            val out = IntArray(a.w * a.h)
            for (y in 0 until a.h) for (x in 0 until a.w) out[y * a.w + x] = tint0(a.px(x, y))
            return PixelBadge(a.w, a.h, out)
        }
        val adv = a.tw + a.gap
        val textW = if (text.isEmpty()) 0 else text.length * adv - a.gap
        val inner = textW + 2 * a.pad
        val w = a.capL + inner + a.capR
        val h = a.h
        val px = IntArray(w * h)
        fun tint(argb: Int): Int {
            if ((argb ushr 24) == 0) return 0
            return (argb and (0xFF shl 24)) or recolor(argb and 0xFFFFFF, spec.hueShift, spec.saturation, spec.lightness)
        }
        for (y in 0 until h) {
            for (x in 0 until a.capL) px[y * w + x] = tint(a.left(x, y))
            val cl = a.fillLeft(y); val cr = a.fillRight(y)
            for (k in 0 until inner) {
                val t = if (inner > 1) k.toDouble() / (inner - 1) else 0.0
                px[y * w + a.capL + k] = tint(lerpArgb(cl, cr, t))
            }
            for (x in 0 until a.capR) px[y * w + (w - a.capR) + x] = tint(a.right(x, y))
        }
        val x0 = a.capL + a.pad
        val mask = ArrayList<Int>()
        for ((i, ch) in text.withIndex()) {
            val rows = (BadgeData.FONT[ch] ?: BadgeData.FONT.getValue(' ')).split('|')
            for (gy in 0 until a.th) {
                val r = rows[(gy * 5) / a.th]
                for (gx in 0 until a.tw) if (r[(gx * 5) / a.tw] == '#') mask.add((a.ty + gy) * w + (x0 + i * adv + gx))
            }
        }
        fun inside(k: Int) = k >= 0 && k < px.size
        val shadowRgb: Int? = if (!spec.shadow) null else spec.shadowColor ?: if (a.shadow >= 0) recolor(a.shadow, spec.hueShift, spec.saturation, spec.lightness) else null
        if (shadowRgb != null) for (k in mask) {
            val x = k % w; val y = k / w
            if (x + 1 < w && y + 1 < h) px[(y + 1) * w + x + 1] = 0xFF000000.toInt() or shadowRgb
        }
        val top = spec.textTop ?: recolor(a.top, spec.hueShift, spec.saturation, spec.lightness)
        val bot = spec.textBottom ?: recolor(a.bottom, spec.hueShift, spec.saturation, spec.lightness)
        for (k in mask) {
            val x = k % w; val y = k / w
            if (x >= w || y >= h || !inside(k)) continue
            val t = (y - a.ty).toDouble() / maxOf(1, a.th - 1)
            px[k] = 0xFF000000.toInt() or ColorMath.lerp(top, bot, t.coerceIn(0.0, 1.0))
        }
        return PixelBadge(w, h, px)
    }

    /** The 10 ready-made designs of one template family. */
    fun designs(family: String): List<TemplateSpec> = TemplateData.DESIGNS.filter { it.family == family }.map { d ->
        val a = art(d.art)
        var shift = if (d.hue == null) 0.0 else d.hue - a.baseHue
        while (shift > 180) shift -= 360; while (shift < -180) shift += 360
        TemplateSpec(art = d.art, text = d.text, hueShift = shift)
    }

    val families: List<Pair<String, String>> get() = TemplateData.FAMILIES
}
