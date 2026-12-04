package dev.kyle.mctools.ranks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kyle.mctools.core.badge.BadgeData
import dev.kyle.mctools.core.badge.BadgePalette
import dev.kyle.mctools.core.badge.BadgeRenderer
import dev.kyle.mctools.core.badge.BadgeShape
import dev.kyle.mctools.core.badge.BadgeSpec
import dev.kyle.mctools.core.badge.IconColors
import dev.kyle.mctools.core.badge.PrefixMode
import dev.kyle.mctools.core.badge.Rank
import dev.kyle.mctools.core.badge.RankExport
import dev.kyle.mctools.core.badge.PixelBadge
import dev.kyle.mctools.core.badge.TemplateRenderer
import dev.kyle.mctools.core.badge.TemplateSpec
import androidx.compose.ui.platform.LocalContext
import kotlin.math.roundToInt
import dev.kyle.mctools.ui.SmallButton

@Composable
fun RankEditPanel(rank: Rank, index: Int, onChange: (Rank) -> Unit, onBack: () -> Unit, onDelete: () -> Unit, onDraw: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val spec = rank.spec
    fun setSpec(s: BadgeSpec) = onChange(rank.copy(spec = s))

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(20.dp, 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(cs.surface).clickable(role = Role.Button, onClick = onBack), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to ranks")
            }
            Text("Edit rank", style = MaterialTheme.typography.titleLarge)
        }
        // live preview stays on screen while you edit
        val pixels = remember(rank) { rank.pixels() }
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cs.surface).padding(10.dp), contentAlignment = Alignment.Center) { PixelBadgeImage(pixels, 230.dp) }
            ChatPreview(pixels, "Kyle", ": hello!", 2.5.dp)
            Text("Chat preview (approximate, Minecraft font)", fontSize = 12.sp, color = cs.onSurfaceVariant)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            val tpl = rank.template
            when {
                rank.custom != null -> Section("Hand-drawn badge") {
                    Text("This badge was drawn pixel by pixel, so the text and color settings no longer apply to it.", fontSize = 13.sp, color = cs.onSurfaceVariant)
                    SmallButton("Go back to the original design", { onChange(rank.copy(custom = null)) })
                }
                tpl != null -> TemplateStyleSection(tpl) { onChange(rank.copy(template = it)) }
                else -> {
                    TemplateSection(spec, ::setSpec)
                    TextSection(spec, ::setSpec)
                    ColorsSection(spec, ::setSpec)
                    IconSection(spec, ::setSpec)
                }
            }
            DrawExportSection(rank, pixels, onChange, onDraw)
            RankSection(rank, index, onChange, onDelete)
            Box(Modifier.size(24.dp))
        }
    }
}

@Composable
private fun TemplateSection(spec: BadgeSpec, setSpec: (BadgeSpec) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Section("Template") {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            BadgeShape.entries.forEach { sh ->
                val on = spec.shape == sh
                val shape = RoundedCornerShape(12.dp)
                Column(
                    Modifier.clip(shape).border(if (on) 2.dp else 1.dp, if (on) cs.primary else cs.outline, shape)
                        .clickable(role = Role.Button) {
                            setSpec(spec.copy(shape = sh, text = spec.text.uppercase().take(if (spec.autoWidth) BadgeRenderer.MAX_AUTO_LETTERS else BadgeRenderer.maxLetters(sh)), iconOffsetX = 0))
                        }.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp), horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    BadgeImage(spec.copy(shape = sh, text = spec.text.take(if (spec.autoWidth) BadgeRenderer.MAX_AUTO_LETTERS else BadgeRenderer.maxLetters(sh))), 150.dp)
                    Text(sh.label, fontSize = 14.sp, color = if (on) cs.primary else cs.onSurface)
                }
            }
        }
    }
}

@Composable
private fun TextSection(spec: BadgeSpec, setSpec: (BadgeSpec) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Section("Text") {
        Field("Text (${spec.cleanText().length}/${spec.letterLimit()})", spec.text, { t ->
            setSpec(spec.copy(text = t.uppercase().filter { it in BadgeData.CHARS }.take(spec.letterLimit())))
        })
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Switch(checked = spec.autoWidth, onCheckedChange = { setSpec(spec.copy(autoWidth = it)) }); Text("Badge grows and shrinks with the text")
        }
        Text("Letters, numbers, space and + - . !", fontSize = 13.sp, color = cs.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !spec.textGradient, onClick = { setSpec(spec.copy(textGradient = false, textBottom = spec.textTop)) }, label = { Text("Solid color") })
            FilterChip(selected = spec.textGradient, onClick = { setSpec(spec.copy(textGradient = true)) }, label = { Text("Gradient (top to bottom)") })
        }
        ColorField(if (spec.textGradient) "Top color" else "Text color", spec.textTop, { setSpec(spec.copy(textTop = it, textBottom = if (spec.textGradient) spec.textBottom else it)) })
        if (spec.textGradient) ColorField("Bottom color", spec.textBottom, { setSpec(spec.copy(textBottom = it)) })
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("White" to 0xFFFFFF, "Gold" to 0xFFDE5C, "Ice" to 0xC8F6FF, "Dark" to 0x24203A, "Pink" to 0xFF96D2).forEach { (n, c) ->
                SmallButton(n, { setSpec(spec.copy(textTop = c, textBottom = c, textGradient = false)) })
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Switch(checked = spec.shadow, onCheckedChange = { setSpec(spec.copy(shadow = it)) }); Text("Text shadow")
        }
        if (spec.shadow) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Switch(checked = spec.shadowColor == null, onCheckedChange = { setSpec(spec.copy(shadowColor = if (it) null else spec.resolved().outline)) }); Text("Shadow matches the outline")
            }
            spec.shadowColor?.let { sc -> ColorField("Shadow color", sc, { setSpec(spec.copy(shadowColor = it)) }) }
        }
    }
}

@Composable
private fun ColorsSection(spec: BadgeSpec, setSpec: (BadgeSpec) -> Unit) {
    var hue by remember { mutableFloatStateOf(252.8f) }
    var styleIdx by remember { mutableIntStateOf(0) }
    fun applyStyle(h: Float, i: Int) {
        val st = BadgeData.STYLES[i]
        setSpec(spec.copy(palette = BadgePalette.style(h.toDouble(), st.sat, st.light), autoBorder = false))
    }
    Section("Colors") {
        Text("Quick style", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Slider(value = hue, onValueChange = { hue = it; applyStyle(it, styleIdx) }, valueRange = 0f..360f)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BadgeData.STYLES.forEachIndexed { i, st -> FilterChip(selected = styleIdx == i, onClick = { styleIdx = i; applyStyle(hue, i) }, label = { Text(st.label) }) }
        }
        ColorField("Primary color", spec.palette.primary, { setSpec(spec.copy(palette = spec.palette.copy(primary = it))) })
        ColorField("Secondary color", spec.palette.secondary, { setSpec(spec.copy(palette = spec.palette.copy(secondary = it))) })
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Switch(checked = spec.autoBorder, onCheckedChange = { on ->
                if (on) setSpec(spec.copy(autoBorder = true)) else setSpec(spec.copy(autoBorder = false, palette = spec.resolved()))
            })
            Text("Border colors follow primary and secondary")
        }
        if (!spec.autoBorder) {
            ColorField("Border (light edge)", spec.palette.light, { setSpec(spec.copy(palette = spec.palette.copy(light = it))) })
            ColorField("Base (bottom edge)", spec.palette.dark, { setSpec(spec.copy(palette = spec.palette.copy(dark = it))) })
            ColorField("Outline", spec.palette.outline, { setSpec(spec.copy(palette = spec.palette.copy(outline = it))) })
        }
        SmallButton("Reset to Adept purple", { setSpec(spec.copy(palette = BadgePalette.ADEPT, autoBorder = false)) })
    }
}

@Composable
private fun IconSection(spec: BadgeSpec, setSpec: (BadgeSpec) -> Unit) {
    val cs = MaterialTheme.colorScheme
    var editing by remember { mutableStateOf(false) }
    var brush by remember { mutableStateOf('l') }
    Section("Icon") {
        BadgeData.ICONS.entries.chunked(6).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                row.forEach { (name, rows) ->
                    val on = spec.iconName == name
                    val shape = RoundedCornerShape(8.dp)
                    Box(
                        Modifier.clip(shape).border(if (on) 2.dp else 1.dp, if (on) cs.primary else cs.outline, shape).padding(3.dp)
                            .clickable(role = Role.Button) { setSpec(spec.copy(icon = rows, iconName = name)) },
                    ) { IconImage(rows, spec.iconColors, 5.dp, rgbColor(spec.palette.primary)) }
                }
            }
        }
        SmallButton("No icon", { setSpec(spec.copy(icon = emptyList(), iconName = "none")) })
        Text("Icon colors", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BadgeData.ICON_SCHEMES.keys.forEach { id -> FilterChip(selected = spec.iconColors == IconColors.scheme(id), onClick = { setSpec(spec.copy(iconColors = IconColors.scheme(id))) }, label = { Text(id) }) }
        }
        ColorField("Icon dark shade", spec.iconColors.d, { setSpec(spec.copy(iconColors = spec.iconColors.with('d', it))) })
        ColorField("Icon mid shade", spec.iconColors.m, { setSpec(spec.copy(iconColors = spec.iconColors.with('m', it))) })
        ColorField("Icon light shade", spec.iconColors.l, { setSpec(spec.copy(iconColors = spec.iconColors.with('l', it))) })
        ColorField("Icon highlight", spec.iconColors.w, { setSpec(spec.copy(iconColors = spec.iconColors.with('w', it))) })
        if (spec.shape != BadgeShape.BOX) {
            Text("Icon position", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Slider(value = spec.iconOffsetX.toFloat(), onValueChange = { setSpec(spec.copy(iconOffsetX = it.toInt())) }, valueRange = -1f..4f, steps = 4)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Switch(checked = editing, onCheckedChange = { editing = it }); Text("Draw the icon pixel by pixel")
        }
        if (editing) {
            val rows = if (spec.icon.size == 7) spec.icon else List(7) { "........" }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf('d' to "Dark", 'm' to "Mid", 'l' to "Light", 'w' to "Shine", '.' to "Erase").forEach { (b, n) ->
                    FilterChip(selected = brush == b, onClick = { brush = b }, label = { Text(n) })
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                for (y in 0 until 7) Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    for (x in 0 until 8) {
                        val c = spec.iconColors.of(rows[y][x])
                        Box(
                            Modifier.size(34.dp).background(if (c != null) rgbColor(c) else rgbColor(spec.palette.primary)).border(1.dp, cs.outline)
                                .clickable(role = Role.Button) {
                                    val next = rows.mapIndexed { yy, r -> if (yy == y) r.replaceRange(x, x + 1, brush.toString()) else r }
                                    setSpec(spec.copy(icon = next, iconName = "custom"))
                                },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RankSection(rank: Rank, index: Int, onChange: (Rank) -> Unit, onDelete: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var weightText by remember(rank.id) { mutableStateOf(rank.weight.toString()) }
    Section("Rank") {
        Field("Group name (your permission group)", rank.group, { onChange(rank.copy(group = it.trim().replace(' ', '_'))) })
        Field("Weight (LuckPerms priority)", weightText, { t -> weightText = t; t.trim().toIntOrNull()?.let { onChange(rank.copy(weight = it.coerceIn(-100000, 100000))) } })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PrefixMode.entries.forEach { m -> FilterChip(selected = rank.mode == m, onClick = { onChange(rank.copy(mode = m)) }, label = { Text(m.label) }) }
        }
        if (rank.mode == PrefixMode.IMAGE_TEXT) {
            Field("Extra text after the badge", rank.extraText, { onChange(rank.copy(extraText = it)) })
            ColorField("Extra text color", rank.extraColor, { onChange(rank.copy(extraColor = it)) })
        }
        Text("Prefix written to your config:", fontSize = 13.sp, color = cs.onSurfaceVariant)
        Text(RankExport.prefix(rank, index), fontFamily = FontFamily.Monospace, fontSize = 13.sp)
        Text("The first character is the badge (a private-use character that only your pack knows).", fontSize = 13.sp, color = cs.onSurfaceVariant)
        SmallButton("Delete this rank", onDelete, color = cs.error)
    }
}

@Composable
private fun TemplateStyleSection(t: TemplateSpec, setT: (TemplateSpec) -> Unit) {
    val cs = MaterialTheme.colorScheme
    Section("Text and colors") {
        Field("Text (${t.cleanText().length}/${TemplateRenderer.MAX_LETTERS})", t.text, { s ->
            setT(t.copy(text = s.uppercase().filter { it in BadgeData.CHARS }.take(TemplateRenderer.MAX_LETTERS)))
        })
        Text("The badge gets longer or shorter to fit the word.", fontSize = 13.sp, color = cs.onSurfaceVariant)
        Text("Hue", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Slider(value = t.hueShift.toFloat(), onValueChange = { setT(t.copy(hueShift = it.toDouble())) }, valueRange = -180f..180f)
        Text("Saturation", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Slider(value = t.saturation.toFloat(), onValueChange = { setT(t.copy(saturation = it.toDouble())) }, valueRange = 0f..1.6f)
        Text("Lightness", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Slider(value = t.lightness.toFloat(), onValueChange = { setT(t.copy(lightness = it.toDouble())) }, valueRange = -0.3f..0.3f)
        SmallButton("Reset colors", { setT(t.copy(hueShift = 0.0, saturation = 1.0, lightness = 0.0)) })
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Switch(checked = t.textTop != null, onCheckedChange = { on -> setT(if (on) t.copy(textTop = 0xFFFFFF, textBottom = 0xFFFFFF) else t.copy(textTop = null, textBottom = null)) })
            Text("Choose the text color myself")
        }
        t.textTop?.let { top ->
            ColorField("Text top", top, { setT(t.copy(textTop = it)) })
            ColorField("Text bottom", t.textBottom ?: top, { setT(t.copy(textBottom = it)) })
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Switch(checked = t.shadow, onCheckedChange = { setT(t.copy(shadow = it)) }); Text("Text shadow")
        }
    }
}

@Composable
private fun DrawExportSection(rank: Rank, pixels: PixelBadge, onChange: (Rank) -> Unit, onDraw: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    var saved by remember { mutableStateOf<String?>(null) }
    Section("Draw, size and save") {
        SmallButton("Draw / edit pixels by hand", onDraw)
        Text("Full pixel editor: pen, eraser, fill, shapes, icon stamps, canvas size.", fontSize = 13.sp, color = cs.onSurfaceVariant)
        Text("Export size: ${rank.exportScale}x  (${pixels.w * rank.exportScale} x ${pixels.h * rank.exportScale} px)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Slider(value = rank.exportScale.toFloat(), onValueChange = { onChange(rank.copy(exportScale = it.roundToInt().coerceIn(1, 12))) }, valueRange = 1f..12f, steps = 10)
        Text("1x is the original pixel size. A bigger size makes a sharper PNG; it is drawn the same size in chat.", fontSize = 13.sp, color = cs.onSurfaceVariant)
        SmallButton("Save to my gallery", { MyGallery.add(ctx, rank); saved = "Saved. Find it under \"My badges\" in the template gallery." })
        saved?.let { Text(it, fontSize = 13.sp, color = cs.primary) }
    }
}
