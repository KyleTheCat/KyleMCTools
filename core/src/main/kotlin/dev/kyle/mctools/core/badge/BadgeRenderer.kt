package dev.kyle.mctools.core.badge

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sin

/**
 * Draws a rank badge into an 80x16 ARGB pixel array (0 = transparent). This is a port of the verified Python generator:
 * the BOX shape reproduces adept.png pixel for pixel.
 */
object BadgeRenderer {
    const val W = 80
    const val H = 16
    private const val OPAQUE = 0xFF000000.toInt()

    // flag geometry
    private const val X0 = 6
    private const val X1 = 77
    private val DEPTH = mapOf(3 to 0, 4 to 2, 5 to 4, 6 to 6, 7 to 8, 8 to 8, 9 to 6, 10 to 4, 11 to 2, 12 to 0)
    private val N8 = listOf(-1 to -1, 0 to -1, 1 to -1, -1 to 0, 1 to 0, -1 to 1, 0 to 1, 1 to 1)
    private val N4 = listOf(0 to -1, -1 to 0, 1 to 0, 0 to 1)

    private fun rightEdge(shape: BadgeShape, yr: Int, x1: Int = X1): Int = when (shape) {
        BadgeShape.SWALLOW -> x1 - DEPTH.getValue(yr)
        BadgeShape.POINT -> x1 - ColorMath.rint(abs(yr - 7.5) * 2.2)
        else -> x1
    }

    /** Last text column of a flag whose cloth ends at [x1]. */
    private fun areaRight(shape: BadgeShape, x1: Int): Int = (5..10).minOf { rightEdge(shape, it, x1) } - 1

    private fun shift(shape: BadgeShape, x: Int): Int =
        if (shape != BadgeShape.WAVE || x < 24) 0 else if (sin((x - 24) * 2 * PI / 28) > 0.2) 1 else 0

    /** Most letters that fit on this shape (the text sits between the icon and the notch or point). */
    fun maxLetters(shape: BadgeShape): Int {
        if (shape == BadgeShape.BOX) return 10
        val right = (5..10).minOf { rightEdge(shape, it) } - 1
        return min(8, (right - 16 + 2) / 6)
    }

    private fun put(px: IntArray, x: Int, y: Int, rgb: Int, w: Int = W) { if (x in 0 until w && y in 0 until H) px[y * w + x] = OPAQUE or rgb }

    private fun bgPixel(x: Int, y: Int, p: BadgePalette): Int {
        val m = when (y) { 4 -> false; 5 -> x % 4 == 2; 6 -> x % 4 == 1; 7 -> x % 2 == 0; 8 -> x % 2 == 1; else -> true }
        return if (m) p.secondary else p.primary
    }

    private fun box(px: IntArray, x0: Int, x1: Int, p: BadgePalette, w: Int = W) {
        for (y in 2..13) for (x in x0..x1) {
            val edge = x == x0 || x == x1 || y == 2 || y == 13
            val c = when {
                edge -> p.outline
                y == 12 -> p.dark
                y == 3 || y == 11 || x == x0 + 1 || x == x1 - 1 -> p.light
                else -> bgPixel(x, y, p)
            }
            put(px, x, y, c, w)
        }
    }

    /** The classic fixed 80x16 badge (what adept.png is). */
    fun render(spec: BadgeSpec): IntArray = draw(spec, spec.cleanText().take(maxLetters(spec.shape)), W, 77, X1)

    /** Most letters when the badge grows with the text. */
    const val MAX_AUTO_LETTERS = 16

    /** A badge that is as wide as its text needs: short words give a short badge, long words a long one. */
    fun renderAuto(spec: BadgeSpec): PixelBadge {
        val text = spec.cleanText().take(MAX_AUTO_LETTERS)
        val textW = if (text.isEmpty()) 0 else 6 * text.length - 1
        val boxX1 = 18 + (textW + 6)
        var flagX1 = 20
        while (areaRight(spec.shape, flagX1) - 16 + 1 < textW + 6 && flagX1 < 400) flagX1++
        val x1 = if (spec.shape == BadgeShape.BOX) boxX1 else flagX1
        val w = x1 + 3
        return PixelBadge(w, H, draw(spec, text, w, boxX1, flagX1))
    }

    private fun draw(spec: BadgeSpec, text: String, w: Int, boxX1: Int, flagX1: Int): IntArray {
        val px = IntArray(w * H)
        val p = spec.resolved()
        val shape = spec.shape
        val iconX: Int
        if (shape == BadgeShape.BOX) {
            box(px, 2, 13, p, w); box(px, 15, boxX1, p, w)
            iconX = 4
        } else {
            drawFlag(px, shape, p, w, flagX1)
            iconX = 7 + spec.iconOffsetX
        }
        for ((dy, row) in spec.icon.withIndex()) for ((dx, ch) in row.withIndex()) {
            val c = spec.iconColors.of(ch) ?: continue
            put(px, iconX + dx, 4 + dy, c, w)
        }
        drawText(px, shape, text, spec, p, w, boxX1, flagX1)
        return px
    }

    private fun drawFlag(px: IntArray, shape: BadgeShape, p: BadgePalette, w: Int, x1: Int) {
        val m = HashMap<Int, Int>()   // y*w+x -> row inside the cloth (3..12)
        for (x in X0..x1) {
            val s = shift(shape, x)
            for (yr in 3..12) if (x <= rightEdge(shape, yr, x1)) m[(yr + s) * w + x] = yr
        }
        val outline = HashSet<Int>()
        for (k in m.keys) {
            val x = k % w; val y = k / w
            for ((dx, dy) in N8) {
                val nx = x + dx; val ny = y + dy
                if (nx in 0 until w && ny in 0 until H && !m.containsKey(ny * w + nx)) outline.add(ny * w + nx)
            }
        }
        for (k in outline) put(px, k % w, k / w, p.outline, w)
        for ((k, yr) in m) {
            val x = k % w; val y = k / w
            val c = when {
                yr == 12 -> p.dark
                yr == 11 || N4.any { (dx, dy) -> !m.containsKey((y + dy) * w + (x + dx)) } -> p.light
                else -> bgPixel(x, yr, p)
            }
            put(px, x, y, c, w)
        }
        for (y in 1..14) for (x in 2..5) {
            val c = if (y == 1 || y == 14 || x == 2 || x == 5) p.outline else if (x == 3) p.light else p.dark
            put(px, x, y, c, w)
        }
        put(px, 3, 0, p.outline, w); put(px, 4, 0, p.outline, w)
    }

    private fun drawText(px: IntArray, shape: BadgeShape, text: String, spec: BadgeSpec, p: BadgePalette, w: Int, boxX1: Int, flagX1: Int) {
        if (text.isEmpty()) return
        val width = 6 * text.length - 1
        val x0 = if (shape == BadgeShape.BOX) 17 + ((boxX1 - 18) - width) / 2 else {
            val left = 16; val right = areaRight(shape, flagX1)
            left + ((right - left + 1) - width) / 2
        }
        val mask = LinkedHashSet<Int>()
        for ((i, ch) in text.withIndex()) {
            val glyph = BadgeData.FONT[ch] ?: continue
            for ((gy, row) in glyph.split('|').withIndex()) for ((gx, c) in row.withIndex()) {
                if (c == '#') mask.add((5 + gy) * w + (x0 + i * 6 + gx))
            }
        }
        if (spec.shadow) {
            val sc = spec.shadowColor ?: p.outline
            for (k in mask) put(px, k % w, k / w + 1, sc, w)
        }
        for (k in mask) {
            val y = k / w
            val t = (y - 5) / 4.0
            val c = if (spec.textGradient) ColorMath.lerp(spec.textTop, spec.textBottom, t) else spec.textTop
            put(px, k % w, y, c, w)
        }
    }
}
