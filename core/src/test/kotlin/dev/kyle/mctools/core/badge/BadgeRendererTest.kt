package dev.kyle.mctools.core.badge

import dev.kyle.mctools.core.Js
import dev.kyle.mctools.core.YamlParser
import dev.kyle.mctools.core.arr
import dev.kyle.mctools.core.obj
import dev.kyle.mctools.core.str
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream
import javax.imageio.ImageIO

class BadgeRendererTest {
    private fun res(name: String): ByteArray = javaClass.getResourceAsStream("/badge/$name")!!.readBytes()

    /** ARGB pixels of a PNG, with every fully transparent pixel as 0. */
    private fun pixels(png: ByteArray): IntArray {
        val img = ImageIO.read(ByteArrayInputStream(png))
        assertEquals(80, img.width); assertEquals(16, img.height)
        return IntArray(80 * 16) { val c = img.getRGB(it % 80, it / 80); if ((c ushr 24) == 0) 0 else c }
    }

    private fun col(s: String) = ColorMath.parse(s)!!

    private fun specOf(c: JsonObject): BadgeSpec {
        val p = c.obj("palette")!!
        val shadow = (c["shadow"] as? JsonPrimitive)?.takeIf { it.isString }?.content
        val ic = c.obj("iconColors")!!
        val top = col(c.str("textTop")!!); val bottom = col(c.str("textBottom")!!)
        return BadgeSpec(
            shape = BadgeShape.valueOf(c.str("shape")!!), text = c.str("text")!!,
            palette = BadgePalette(col(p.str("primary")!!), col(p.str("secondary")!!), col(p.str("light")!!), col(p.str("dark")!!), col(p.str("outline")!!)),
            textTop = top, textBottom = bottom, textGradient = top != bottom,
            shadow = shadow != null, shadowColor = if (shadow == null || shadow == "outline") null else col(shadow),
            icon = c.arr("icon")!!.map { (it as JsonPrimitive).content }, iconName = "case",
            iconColors = IconColors(col(ic.str("d")!!), col(ic.str("m")!!), col(ic.str("l")!!), col(ic.str("w")!!)),
        )
    }

    @Test fun adeptIsReproducedPixelForPixel() {
        assertArrayEquals(pixels(res("adept.png")), BadgeRenderer.render(BadgeSpec.adept()).map { if ((it ushr 24) == 0) 0 else it }.toIntArray())
    }

    @Test fun autoBorderFromPrimaryGivesTheOriginalPurple() {
        assertEquals(BadgePalette.ADEPT, BadgePalette.fromPrimary(0x9C8BDB))
        val auto = BadgeSpec.adept().copy(palette = BadgePalette(0x9C8BDB, 0x7864C6, 0, 0, 0), autoBorder = true)
        assertArrayEquals(BadgeRenderer.render(BadgeSpec.adept()), BadgeRenderer.render(auto))
    }

    @Test fun makerProjectImportRendersTheSameBadge() {
        val spec = MakerImport.parse(String(res("adept_project.json")))!!
        assertEquals("ADEPT", spec.text)
        assertArrayEquals(BadgeRenderer.render(BadgeSpec.adept()), BadgeRenderer.render(spec))
        assertNull(MakerImport.parse("not json"))
    }

    @Test fun allShapesMatchTheVerifiedGenerator() {
        val cases = Js.parseObject("{\"c\":" + String(res("cases.json")) + "}")!!.arr("c") as JsonArray
        assertTrue(cases.size >= 15)
        for (el in cases) {
            val c = el as JsonObject
            val spec = specOf(c)
            val expected = pixels(res(c.str("file")!!))
            val actual = BadgeRenderer.render(spec).map { if ((it ushr 24) == 0) 0 else it }.toIntArray()
            val diff = expected.indices.count { expected[it] != actual[it] }
            assertEquals("${c.str("file")} (${spec.shape}) differs in $diff pixels", 0, diff)
        }
    }

    @Test fun pngWriterRoundTrips() {
        val spec = BadgeSpec.forShape(BadgeShape.WAVE).copy(text = "TEST1", textGradient = true, textTop = 0xFFFFFF, textBottom = 0xFFC845)
        val png = PngWriter.encode(spec)
        assertArrayEquals(BadgeRenderer.render(spec).map { if ((it ushr 24) == 0) 0 else it }.toIntArray(), pixels(png))
    }

    @Test fun textRulesAndLimits() {
        assertEquals("VIP+", BadgeSpec(text = "vip+").cleanText())
        assertEquals("A1-B", BadgeSpec(text = "a1-b?#").cleanText())
        assertEquals(10, BadgeSpec(text = "ABCDEFGHIJKLMNOP").cleanText().length)
        assertEquals(8, BadgeSpec(shape = BadgeShape.POINT, text = "ABCDEFGHIJKL").cleanText().length)
        assertEquals(10, BadgeRenderer.maxLetters(BadgeShape.BOX))
        for (s in BadgeShape.entries) assertTrue(BadgeRenderer.maxLetters(s) in 6..10)
        for (s in BadgeShape.entries) {      // a full-length name never leaves the image or throws
            val px = BadgeRenderer.render(BadgeSpec(shape = s, text = "WWWWWWWWWW"))
            assertEquals(80 * 16, px.size)
        }
    }

    @Test fun noIconAndShadowOffStillRender() {
        val a = BadgeRenderer.render(BadgeSpec(icon = emptyList()))
        val b = BadgeRenderer.render(BadgeSpec())
        assertTrue(a.indices.any { a[it] != b[it] })
        val noShadow = BadgeRenderer.render(BadgeSpec(shadow = false))
        assertTrue(noShadow.indices.any { noShadow[it] != b[it] })
    }

    @Test fun projectJsonRoundTripKeepsEverything() {
        val spec = BadgeSpec(
            shape = BadgeShape.SWALLOW, text = "KING", palette = BadgePalette.style(140.0, 1.3, -0.02), autoBorder = true,
            textTop = 0xFFFFFF, textBottom = 0xFFC845, textGradient = true, shadow = true, shadowColor = 0x112233,
            icon = BadgeData.ICONS["crown"]!!, iconName = "crown", iconColors = IconColors.scheme("gold"), iconOffsetX = 1,
        )
        val project = RankProject("ranks", setOf(PrefixFormat.LUCKPERMS, PrefixFormat.TAB), 8, listOf(
            Rank("owner", "owner", 100, spec, PrefixMode.IMAGE_TEXT, "Owner", 0xFF5555),
            Rank("none", "member", 1, BadgeSpec(icon = emptyList(), iconName = "none")),
        ))
        val back = RankProjectJson.decode(RankProjectJson.encode(project))!!
        assertEquals(project, back)
        assertNull(RankProjectJson.decode("{ broken"))
        assertEquals(0, RankProjectJson.decode("{}")!!.ranks.size)
    }

    @Test fun exportsAreConsistent() {
        val project = RankProject("ranks", setOf(PrefixFormat.LUCKPERMS), 8, listOf(
            Rank("owner", "owner", 100, BadgeSpec()),
            Rank("vip", "vip", 50, BadgeSpec(text = "VIP"), PrefixMode.IMAGE_TEXT, "VIP", 0xFFAA00),
        ))
        assertEquals("&f\uE000&r ", RankExport.prefix(project.ranks[0], 0))
        assertEquals("&f\uE001 &#FFAA00VIP&r ", RankExport.prefix(project.ranks[1], 1))
        val lp = RankExport.luckPerms(project)
        assertTrue(lp, lp.contains("/lp group owner meta setprefix 100 \"&f\uE000&r \""))
        val tab = YamlParser.parseMap(RankExport.tab(project))
        assertEquals("&f\uE000&r ", (tab["owner"] as Map<*, *>)["tabprefix"])
        val font = Js.parseObject(RankExport.fontJson(project))!!.arr("providers")!!
        val p0 = font[1] as JsonObject
        assertEquals("bitmap", p0.str("type")); assertEquals("ranks:font/vip.png", p0.str("file"))
        assertEquals("\uE001", ((p0.arr("chars")!![0]) as JsonPrimitive).content)
        val names = ArrayList<String>()
        ZipInputStream(ByteArrayInputStream(RankExport.packPart(project))).use { z -> var e = z.nextEntry; while (e != null) { names += e.name; e = z.nextEntry } }
        assertEquals(listOf("assets/minecraft/font/default.json", "assets/ranks/textures/font/owner.png", "assets/ranks/textures/font/vip.png"), names)
        val all = RankExport.files(project.copy(formats = setOf(PrefixFormat.LUCKPERMS, PrefixFormat.TAB, PrefixFormat.ESSENTIALS))).keys.toList()
        assertEquals(listOf("rank_badges/owner.png", "rank_badges/vip.png", "resourcepack_part.zip", "prefix_commands.txt", "tab_groups.yml", "essentials_chat.yml", "rank_project.json", "README.txt"), all)
        assertEquals(6, RankExport.files(project).size)
        assertNotNull(RankExport.essentials(project)); assertTrue(RankExport.readme(project).contains("U+E000"))
    }

    @Test fun colorMathBasics() {
        assertEquals("#9C8BDB", ColorMath.hex(0x9C8BDB))
        assertEquals(0x9C8BDB, ColorMath.parse("9c8bdb"))
        assertNull(ColorMath.parse("zzz"))
        val x = ColorMath.toHls(0x9C8BDB)
        assertEquals(0x9C8BDB, ColorMath.fromHls(x.h, x.l, x.s))
        assertEquals(0x808080, ColorMath.lerp(0x000000, 0xFFFFFF, 0.5).let { (it and 0xFFFFFF) })
    }
}
