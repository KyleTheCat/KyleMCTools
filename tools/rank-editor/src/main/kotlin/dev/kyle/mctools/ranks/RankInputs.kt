package dev.kyle.mctools.ranks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.kyle.mctools.core.badge.ColorMath
import dev.kyle.mctools.ui.cardStyle

fun rgbColor(c: Int) = Color(0xFF000000.toInt() or (c and 0xFFFFFF))

@Composable
fun Field(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, lines: Int = 1) {
    OutlinedTextField(value = value, onValueChange = onChange, label = { Text(label) }, singleLine = lines == 1, minLines = lines, modifier = modifier.fillMaxWidth())
}

@Composable
fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().cardStyle().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
        content()
    }
}

private val SWATCHES = listOf(
    0xFFFFFF, 0xC8F6FF, 0xFFDE5C, 0xFF5555, 0xFFAA00, 0x55FF55, 0x55FFFF, 0x5555FF, 0xAA00AA,
    0xFF55FF, 0x9C8BDB, 0x7864C6, 0x1F1C34, 0x24203A, 0x000000, 0xAAAAAA, 0x555555, 0xE8E9FB,
)

/** A color box + hex field. Tap the box for sliders and swatches. */
@Composable
fun ColorField(label: String, color: Int, onChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    var text by remember(color) { mutableStateOf(ColorMath.hex(color)) }
    val shape = RoundedCornerShape(10.dp)
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier.size(52.dp).clip(shape).background(rgbColor(color)).border(1.dp, MaterialTheme.colorScheme.outline, shape)
                .clickable(role = Role.Button) { open = true },
        )
        OutlinedTextField(
            value = text, singleLine = true, label = { Text(label) }, modifier = Modifier.weight(1f),
            onValueChange = { t -> text = t.uppercase(); ColorMath.parse(t)?.let { onChange(it) } },
        )
    }
    if (open) ColorDialog(label, color, onChange) { open = false }
}

@Composable
private fun ColorDialog(label: String, color: Int, onChange: (Int) -> Unit, onClose: () -> Unit) {
    val start = remember { ColorMath.toHls(color) }
    var h by remember { mutableFloatStateOf((start.h * 360).toFloat()) }
    var s by remember { mutableFloatStateOf((start.s * 100).toFloat()) }
    var l by remember { mutableFloatStateOf((start.l * 100).toFloat()) }
    val current = ColorMath.fromHls(h / 360.0, l / 100.0, s / 100.0)
    fun apply() = onChange(ColorMath.fromHls(h / 360.0, l / 100.0, s / 100.0))
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = { TextButton(onClick = onClose) { Text("Done") } },
        title = { Text(label) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(10.dp)).background(rgbColor(current)))
                Text("Hue"); Slider(value = h, onValueChange = { h = it; apply() }, valueRange = 0f..360f)
                Text("Saturation"); Slider(value = s, onValueChange = { s = it; apply() }, valueRange = 0f..100f)
                Text("Lightness"); Slider(value = l, onValueChange = { l = it; apply() }, valueRange = 0f..100f)
                SWATCHES.chunked(9).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEach { c ->
                            Box(
                                Modifier.size(26.dp).clip(RoundedCornerShape(6.dp)).background(rgbColor(c)).border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp))
                                    .clickable(role = Role.Button) {
                                        val x = ColorMath.toHls(c); h = (x.h * 360).toFloat(); s = (x.s * 100).toFloat(); l = (x.l * 100).toFloat(); onChange(c)
                                    },
                            )
                        }
                    }
                }
            }
        },
    )
}
