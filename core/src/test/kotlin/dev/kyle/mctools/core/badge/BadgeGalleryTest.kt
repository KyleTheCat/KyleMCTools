package dev.kyle.mctools.core.badge

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BadgeGalleryTest {
    @Test fun hasFiftyUniqueDesigns() {
        assertEquals(50, BadgeGallery.DESIGNS.size)
        assertEquals(50, BadgeGallery.DESIGNS.map { it.name }.toSet().size)
    }

    @Test fun everyDesignFitsEveryShapeAndRenders() {
        for (shape in BadgeShape.entries) for (d in BadgeGallery.DESIGNS) {
            val spec = d.spec(shape)
            assertEquals("${d.name} must fit ${shape.label}", d.name, spec.cleanText())
            assertTrue(BadgeData.ICONS.containsKey(d.icon))
            val pb = spec.pixels(); assertEquals(pb.w * pb.h, pb.px.size); assertTrue(pb.w <= 80 || d.name.length > 8)
        }
    }
}
