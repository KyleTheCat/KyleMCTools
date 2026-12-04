package dev.kyle.mctools.core.badge

/** A badge as pixels: [w] x [h] ARGB ints (0 alpha = transparent). Treat it as read-only; use [copy] before changing. */
class PixelBadge(val w: Int, val h: Int, val px: IntArray) {
    init { require(w > 0 && h > 0 && px.size == w * h) { "bad pixel size" } }

    fun get(x: Int, y: Int): Int = if (x in 0 until w && y in 0 until h) px[y * w + x] else 0
    fun copy() = PixelBadge(w, h, px.copyOf())

    override fun equals(other: Any?) = other is PixelBadge && w == other.w && h == other.h && px.contentEquals(other.px)
    override fun hashCode() = (w * 31 + h) * 31 + px.contentHashCode()

    /** Each pixel becomes a [k] x [k] block (nearest neighbour, so edges stay sharp). */
    fun scaled(k: Int): PixelBadge {
        if (k <= 1) return this
        val nw = w * k; val nh = h * k
        val out = IntArray(nw * nh)
        for (y in 0 until nh) {
            val sy = y / k
            for (x in 0 until nw) out[y * nw + x] = px[sy * w + x / k]
        }
        return PixelBadge(nw, nh, out)
    }

    /** A new canvas with columns/rows added (positive) or cut (negative) on each side. Added pixels are transparent. */
    fun resized(left: Int, right: Int, top: Int, bottom: Int): PixelBadge {
        val nw = (w + left + right).coerceIn(1, MAX_W); val nh = (h + top + bottom).coerceIn(1, MAX_H)
        val out = IntArray(nw * nh)
        for (y in 0 until nh) for (x in 0 until nw) out[y * nw + x] = get(x - left, y - top)
        return PixelBadge(nw, nh, out)
    }

    companion object {
        const val MAX_W = 400
        const val MAX_H = 64
        const val MAX_SCALE = 12

        fun blank(w: Int, h: Int) = PixelBadge(w, h, IntArray(w * h))

        /** "count*AARRGGBB" runs separated by commas; small and easy to store in the project file. */
        fun encode(b: PixelBadge): String {
            val sb = StringBuilder()
            var i = 0
            while (i < b.px.size) {
                var j = i + 1
                while (j < b.px.size && b.px[j] == b.px[i]) j++
                if (sb.isNotEmpty()) sb.append(',')
                sb.append(j - i).append('*').append("%08X".format(b.px[i]))
                i = j
            }
            return sb.toString()
        }

        fun decode(w: Int, h: Int, text: String): PixelBadge? {
            if (w !in 1..MAX_W || h !in 1..MAX_H) return null
            val out = IntArray(w * h)
            var pos = 0
            for (run in text.split(',')) {
                val parts = run.split('*')
                if (parts.size != 2) return null
                val n = parts[0].trim().toIntOrNull() ?: return null
                val c = parts[1].trim().toLongOrNull(16)?.toInt() ?: return null
                if (n < 0 || pos + n > out.size) return null
                for (k in 0 until n) out[pos + k] = c
                pos += n
            }
            return if (pos == out.size) PixelBadge(w, h, out) else null
        }
    }
}
