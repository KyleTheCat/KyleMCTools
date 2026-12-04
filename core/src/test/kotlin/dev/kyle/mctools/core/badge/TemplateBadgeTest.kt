package dev.kyle.mctools.core.badge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateBadgeTest {
    @Test fun fourteenFamiliesWithAtLeastTenDesignsEach() {
        assertEquals(14, TemplateRenderer.families.size)
        for ((id, _) in TemplateRenderer.families) assertTrue(id, TemplateRenderer.designs(id).size >= 10)
        assertTrue(TemplateData.DESIGNS.size >= 160)
    }

    @Test fun referenceWordGivesTheOriginalPicture() {
        for (a in TemplateData.ARTS) {
            val b = TemplateRenderer.render(TemplateSpec(a.id, a.word))
            assertEquals(a.id, a.w, b.w)
            assertEquals(a.id, a.h, b.h)
            for (y in 0 until a.h) for (x in 0 until a.w) assertEquals(a.px(x, y), b.get(x, y))
        }
    }

    @Test fun badgeGrowsWithTheText() {
        for (a in TemplateData.ARTS) {
            val short = TemplateRenderer.render(TemplateSpec(a.id, "AB"))
            val long = TemplateRenderer.render(TemplateSpec(a.id, "ABCDEFGHIJ"))
            assertEquals(a.h, short.h)
            assertTrue(a.id, long.w > short.w)
        }
    }

    @Test fun everyDesignRenders() {
        for ((id, _) in TemplateRenderer.families) for (s in TemplateRenderer.designs(id)) {
            val b = s.pixels()
            assertTrue(b.px.any { it ushr 24 != 0 })
        }
    }

    @Test fun adeptBadgeFollowsTheText() {
        val a = BadgeSpec(text = "MOD", autoWidth = true).pixels()
        val b = BadgeSpec(text = "LEGENDARY", autoWidth = true).pixels()
        assertTrue(a.w < b.w)
        for (shape in BadgeShape.entries) assertTrue(BadgeSpec(shape = shape, text = "VIPPLUS", autoWidth = true).pixels().w > 20)
    }

    @Test fun pixelCodecAndScale() {
        val b = TemplateSpec(TemplateData.ARTS.first().id, "TEST").pixels()
        assertEquals(b, PixelBadge.decode(b.w, b.h, PixelBadge.encode(b)))
        val s = b.scaled(12)
        assertEquals(b.w * 12, s.w)
        assertEquals(s.w, PngWriter.encode(b, 12).let { s.w })
    }

    @Test fun projectJsonKeepsTemplatesAndDrawings() {
        val t = TemplateSpec(TemplateData.ARTS.first().id, "HERO", hueShift = 40.0)
        val drawn = PixelBadge.blank(10, 5).also { it.px[3] = 0xFFFF0000.toInt() }
        val p = RankProject(ranks = listOf(Rank("a", "a", 1, BadgeSpec(), template = t, exportScale = 5), Rank("b", "b", 2, BadgeSpec(), custom = drawn)))
        val back = RankProjectJson.decode(RankProjectJson.encode(p))
        assertNotNull(back)
        assertEquals(t, back!!.ranks[0].template)
        assertEquals(5, back.ranks[0].exportScale)
        assertEquals(drawn, back.ranks[1].custom)
    }
}
