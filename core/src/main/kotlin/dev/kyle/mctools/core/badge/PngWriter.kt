package dev.kyle.mctools.core.badge

import java.io.ByteArrayOutputStream
import java.util.zip.CRC32
import java.util.zip.Deflater

object PngWriter {
    /** 8-bit RGBA PNG from ARGB ints (0 alpha = transparent). */
    fun encode(w: Int, h: Int, argb: IntArray): ByteArray {
        val raw = ByteArray((w * 4 + 1) * h)
        var o = 0
        for (y in 0 until h) {
            raw[o++] = 0
            for (x in 0 until w) {
                val c = argb[y * w + x]
                raw[o++] = (c shr 16).toByte(); raw[o++] = (c shr 8).toByte(); raw[o++] = c.toByte(); raw[o++] = (c ushr 24).toByte()
            }
        }
        val def = Deflater(9); def.setInput(raw); def.finish()
        val z = ByteArrayOutputStream(); val buf = ByteArray(4096)
        while (!def.finished()) z.write(buf, 0, def.deflate(buf))
        def.end()
        val out = ByteArrayOutputStream()
        out.write(byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10))
        chunk(out, "IHDR", byteArrayOf(i32(w)[0], i32(w)[1], i32(w)[2], i32(w)[3], i32(h)[0], i32(h)[1], i32(h)[2], i32(h)[3], 8, 6, 0, 0, 0))
        chunk(out, "IDAT", z.toByteArray())
        chunk(out, "IEND", ByteArray(0))
        return out.toByteArray()
    }

    private fun i32(v: Int) = byteArrayOf((v ushr 24).toByte(), (v ushr 16).toByte(), (v ushr 8).toByte(), v.toByte())

    private fun chunk(out: ByteArrayOutputStream, type: String, data: ByteArray) {
        out.write(i32(data.size))
        val t = type.toByteArray(Charsets.ISO_8859_1)
        out.write(t); out.write(data)
        val crc = CRC32(); crc.update(t); crc.update(data)
        out.write(i32(crc.value.toInt()))
    }

    fun encode(spec: BadgeSpec): ByteArray = encode(BadgeRenderer.W, BadgeRenderer.H, BadgeRenderer.render(spec))

    /** The badge as a PNG, every pixel drawn [scale] x [scale] times (1 to 12). */
    fun encode(b: PixelBadge, scale: Int = 1): ByteArray {
        val s = b.scaled(scale.coerceIn(1, PixelBadge.MAX_SCALE))
        return encode(s.w, s.h, s.px)
    }
}
