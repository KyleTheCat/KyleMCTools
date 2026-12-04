package dev.kyle.mctools.ranks

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.kyle.mctools.core.badge.PixelBadge
import dev.kyle.mctools.core.badge.BadgeSpec
import dev.kyle.mctools.core.badge.IconColors
import dev.kyle.mctools.ui.MinecraftFamily

fun pixelBitmap(b: PixelBadge): ImageBitmap = Bitmap.createBitmap(b.px, b.w, b.h, Bitmap.Config.ARGB_8888).asImageBitmap()

/** Pixels drawn sharp. [base] is the on-screen width of an 80 px badge; wider badges get wider (up to 1.8x, then they shrink to fit). */
@Composable
fun PixelBadgeImage(b: PixelBadge, base: Dp, modifier: Modifier = Modifier) {
    val bmp = remember(b) { pixelBitmap(b) }
    val w = minOf(base * (b.w / 80f), base * 1.8f)
    Image(
        bitmap = bmp, contentDescription = "Badge", filterQuality = FilterQuality.None,
        modifier = modifier.size(w, w * (b.h.toFloat() / b.w)),
    )
}

/** The classic badge from its settings. */
@Composable
fun BadgeImage(spec: BadgeSpec, width: Dp, modifier: Modifier = Modifier) {
    val b = remember(spec) { spec.pixels() }
    PixelBadgeImage(b, width, modifier)
}

/** One 8x7 icon on a flat background, for the icon picker and the pixel editor. */
@Composable
fun IconImage(rows: List<String>, colors: IconColors, cell: Dp, bg: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(cell * 8, cell * 7).clip(RoundedCornerShape(4.dp)).background(bg)) {
        val c = cell.toPx()
        for ((y, row) in rows.withIndex()) for ((x, ch) in row.withIndex()) {
            val rgb = colors.of(ch) ?: continue
            drawRect(Color(0xFF000000.toInt() or rgb), Offset(x * c, y * c), Size(c, c))
        }
    }
}

/** A chat line the way Minecraft draws it: the 16 px badge at half size (8 GUI pixels tall), then text in the Minecraft font. */
@Composable
fun ChatPreview(badge: PixelBadge, name: String, message: String, guiPixel: Dp = 3.dp, modifier: Modifier = Modifier) {
    val textPx = guiPixel * 8
    val sp = with(LocalDensity.current) { textPx.toSp() }
    val shadowPx = with(LocalDensity.current) { guiPixel.toPx() }
    Row(
        modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF000000)).padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(guiPixel),
    ) {
        PixelBadgeImage(badge, guiPixel * 40)
        Text(
            "$name$message", color = Color.White,
            style = TextStyle(fontFamily = MinecraftFamily, fontSize = sp, shadow = Shadow(Color(0xFF3F3F3F), Offset(shadowPx, shadowPx))),
        )
    }
}
