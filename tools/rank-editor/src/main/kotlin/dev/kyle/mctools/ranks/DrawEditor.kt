package dev.kyle.mctools.ranks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kyle.mctools.core.badge.BadgeData
import dev.kyle.mctools.core.badge.IconColors
import dev.kyle.mctools.core.badge.PixelBadge
import dev.kyle.mctools.ui.SmallButton
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private enum class Tool(val label: String) {
    PEN("Pen"), ERASER("Eraser"), FILL("Fill"), PICK("Pick color"), LINE("Line"), RECT("Rectangle"), RECTF("Filled rect"),
    OVAL("Oval"), OVALF("Filled oval"), STAMP("Icon stamp"), PAN("Move view"),
}

private fun linePoints(x0: Int, y0: Int, x1: Int, y1: Int): List<Pair<Int, Int>> {
    val out = ArrayList<Pair<Int, Int>>()
    var x = x0; var y = y0
    val dx = abs(x1 - x0); val dy = -abs(y1 - y0)
    val sx = if (x0 < x1) 1 else -1; val sy = if (y0 < y1) 1 else -1
    var err = dx + dy
    while (true) {
        out.add(x to y)
        if (x == x1 && y == y1) break
        val e2 = 2 * err
        if (e2 >= dy) { err += dy; x += sx }
        if (e2 <= dx) { err += dx; y += sy }
    }
    return out
}

private fun rectPoints(x0: Int, y0: Int, x1: Int, y1: Int, filled: Boolean): List<Pair<Int, Int>> {
    val out = ArrayList<Pair<Int, Int>>()
    val l = min(x0, x1); val r = max(x0, x1); val t = min(y0, y1); val b = max(y0, y1)
    for (y in t..b) for (x in l..r) if (filled || x == l || x == r || y == t || y == b) out.add(x to y)
    return out
}

private fun ovalPoints(x0: Int, y0: Int, x1: Int, y1: Int, filled: Boolean): List<Pair<Int, Int>> {
    val out = ArrayList<Pair<Int, Int>>()
    val l = min(x0, x1); val r = max(x0, x1); val t = min(y0, y1); val b = max(y0, y1)
    val cx = (l + r) / 2.0; val cy = (t + b) / 2.0
    val rx = (r - l) / 2.0 + 0.5; val ry = (b - t) / 2.0 + 0.5
    fun inside(x: Int, y: Int): Boolean { val nx = (x - cx) / rx; val ny = (y - cy) / ry; return nx * nx + ny * ny <= 1.0 }
    for (y in t..b) for (x in l..r) {
        if (!inside(x, y)) continue
        if (filled || !inside(x - 1, y) || !inside(x + 1, y) || !inside(x, y - 1) || !inside(x, y + 1)) out.add(x to y)
    }
    return out
}

/** Full pixel editor for a badge: pen, eraser, fill, color picker, shapes, icon stamps, undo, canvas size. */
@Composable
fun DrawEditor(initial: PixelBadge, onDone: (PixelBadge) -> Unit, onCancel: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    var cur by remember { mutableStateOf(initial.copy()) }
    var rev by remember { mutableIntStateOf(0) }
    val undo = remember { ArrayList<PixelBadge>() }
    val redo = remember { ArrayList<PixelBadge>() }
    var tool by remember { mutableStateOf(Tool.PEN) }
    var color by remember { mutableIntStateOf(0xFFFFFF) }
    var brush by remember { mutableIntStateOf(1) }
    var mirror by remember { mutableStateOf(false) }
    var grid by remember { mutableStateOf(true) }
    var iconName by remember { mutableStateOf("star") }
    var scheme by remember { mutableStateOf("gold") }
    var showSize by remember { mutableStateOf(false) }
    val recent = remember { mutableStateOf(listOf<Int>()) }
    val screenW = LocalConfiguration.current.screenWidthDp
    var cell by remember(cur.w) { mutableFloatStateOf(((screenW - 28f) / cur.w).coerceIn(3f, 28f)) }
    var shapeStart by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var shapeEnd by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val hs = rememberScrollState(); val vs = rememberScrollState()

    fun pushUndo() { undo.add(cur.copy()); if (undo.size > 60) undo.removeAt(0); redo.clear() }
    fun touch() { rev++ }
    fun setPx(b: PixelBadge, x: Int, y: Int, argb: Int) { if (x in 0 until b.w && y in 0 until b.h) b.px[y * b.w + x] = argb }
    fun paintCell(b: PixelBadge, x: Int, y: Int, argb: Int) {
        for (dy in 0 until brush) for (dx in 0 until brush) {
            val px = x + dx - (brush - 1) / 2; val py = y + dy - (brush - 1) / 2
            setPx(b, px, py, argb)
            if (mirror) setPx(b, b.w - 1 - px, py, argb)
        }
    }
    fun useColor(c: Int) { color = c; recent.value = (listOf(c) + recent.value.filter { it != c }).take(12) }
    fun fillAt(b: PixelBadge, x: Int, y: Int, argb: Int) {
        if (x !in 0 until b.w || y !in 0 until b.h) return
        val target = b.px[y * b.w + x]
        if (target == argb) return
        val stack = ArrayDeque<Int>(); stack.add(y * b.w + x)
        while (stack.isNotEmpty()) {
            val i = stack.removeLast()
            if (b.px[i] != target) continue
            b.px[i] = argb
            val cx = i % b.w; val cy = i / b.w
            if (cx > 0) stack.add(i - 1); if (cx < b.w - 1) stack.add(i + 1)
            if (cy > 0) stack.add(i - b.w); if (cy < b.h - 1) stack.add(i + b.w)
        }
    }
    fun stamp(b: PixelBadge, x: Int, y: Int) {
        val rows = BadgeData.ICONS[iconName] ?: return
        val ic = IconColors.scheme(scheme)
        for ((dy, row) in rows.withIndex()) for ((dx, ch) in row.withIndex()) {
            val c = ic.of(ch) ?: continue
            setPx(b, x - 4 + dx, y - 3 + dy, 0xFF000000.toInt() or c)
        }
    }
    fun shapeCells(tl: Tool, s: Pair<Int, Int>, e: Pair<Int, Int>): List<Pair<Int, Int>> = when (tl) {
        Tool.LINE -> linePoints(s.first, s.second, e.first, e.second)
        Tool.RECT -> rectPoints(s.first, s.second, e.first, e.second, false)
        Tool.RECTF -> rectPoints(s.first, s.second, e.first, e.second, true)
        Tool.OVAL -> ovalPoints(s.first, s.second, e.first, e.second, false)
        else -> ovalPoints(s.first, s.second, e.first, e.second, true)
    }
    val badgeColors = remember(rev, cur) {
        cur.px.filter { (it ushr 24) == 255 }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(14).map { it.key and 0xFFFFFF }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(12.dp, 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SmallButton("Cancel", onCancel)
            SmallButton("Undo", { if (undo.isNotEmpty()) { redo.add(cur.copy()); cur = undo.removeAt(undo.size - 1); touch() } })
            SmallButton("Redo", { if (redo.isNotEmpty()) { undo.add(cur.copy()); cur = redo.removeAt(redo.size - 1); touch() } })
            Box(Modifier.weight(1f))
            SmallButton("Done", { onDone(cur.copy()) }, color = cs.primary)
        }
        Text("${cur.w} x ${cur.h} px", Modifier.padding(horizontal = 16.dp), fontSize = 13.sp, color = cs.onSurfaceVariant)
        Box(Modifier.weight(1f).fillMaxWidth().padding(8.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF2B2B33)).verticalScroll(vs).horizontalScroll(hs)) {
            Canvas(
                Modifier.size((cur.w * cell).dp, (cur.h * cell).dp).pointerInput(tool, color, brush, mirror, cell, cur.w, cur.h, iconName, scheme) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        if (tool == Tool.PAN) return@awaitEachGesture
                        down.consume()
                        val cpx = cell.dp.toPx()
                        fun gx(o: Offset) = (o.x / cpx).toInt().coerceIn(0, cur.w - 1)
                        fun gy(o: Offset) = (o.y / cpx).toInt().coerceIn(0, cur.h - 1)
                        val argb = 0xFF000000.toInt() or color
                        val sx = gx(down.position); val sy = gy(down.position)
                        pushUndo()
                        when (tool) {
                            Tool.PEN -> { paintCell(cur, sx, sy, argb); touch() }
                            Tool.ERASER -> { paintCell(cur, sx, sy, 0); touch() }
                            Tool.FILL -> { fillAt(cur, sx, sy, argb); if (mirror) fillAt(cur, cur.w - 1 - sx, sy, argb); touch() }
                            Tool.PICK -> {
                                val c = cur.get(sx, sy)
                                if ((c ushr 24) != 0) useColor(c and 0xFFFFFF)
                                if (undo.isNotEmpty()) undo.removeAt(undo.size - 1)
                            }
                            Tool.STAMP -> { stamp(cur, sx, sy); touch() }
                            else -> { shapeStart = sx to sy; shapeEnd = sx to sy; touch() }
                        }
                        var lastX = sx; var lastY = sy
                        do {
                            val ev = awaitPointerEvent()
                            val ch = ev.changes.first()
                            ch.consume()
                            val x = gx(ch.position); val y = gy(ch.position)
                            if (x != lastX || y != lastY) {
                                when (tool) {
                                    Tool.PEN, Tool.ERASER -> {
                                        val v = if (tool == Tool.PEN) argb else 0
                                        for ((px, py) in linePoints(lastX, lastY, x, y)) paintCell(cur, px, py, v)
                                        touch()
                                    }
                                    Tool.PICK -> { val c = cur.get(x, y); if ((c ushr 24) != 0) useColor(c and 0xFFFFFF) }
                                    Tool.STAMP -> {}
                                    Tool.FILL -> {}
                                    else -> { shapeEnd = x to y; touch() }
                                }
                                lastX = x; lastY = y
                            }
                        } while (ev.changes.any { it.pressed })
                        val s = shapeStart; val e = shapeEnd
                        if (s != null && e != null) {
                            for ((px, py) in shapeCells(tool, s, e)) paintCell(cur, px, py, argb)
                            shapeStart = null; shapeEnd = null; touch()
                        }
                    }
                },
            ) {
                val r = rev
                val c = cell.dp.toPx()
                for (y in 0 until cur.h) for (x in 0 until cur.w) {
                    val light = (x + y) % 2 == 0
                    drawRect(if (light) Color(0xFF6A6A74) else Color(0xFF55555F), Offset(x * c, y * c), Size(c, c))
                    val p = cur.px[y * cur.w + x]
                    if ((p ushr 24) != 0) drawRect(Color(p), Offset(x * c, y * c), Size(c, c))
                }
                val s = shapeStart; val e = shapeEnd
                if (s != null && e != null) for ((px, py) in shapeCells(tool, s, e)) {
                    drawRect(Color(0xFF000000.toInt() or color).copy(alpha = 0.7f), Offset(px * c, py * c), Size(c, c))
                }
                if (grid && cell >= 7f) {
                    val line = Color(0x33000000)
                    for (x in 0..cur.w) drawLine(line, Offset(x * c, 0f), Offset(x * c, cur.h * c), 1f)
                    for (y in 0..cur.h) drawLine(line, Offset(0f, y * c), Offset(cur.w * c, y * c), 1f)
                }
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Tool.entries.forEach { t -> FilterChip(selected = tool == t, onClick = { tool = t }, label = { Text(t.label) }) }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(rgbColor(color)).border(2.dp, cs.onSurface, RoundedCornerShape(8.dp)))
                (recent.value + badgeColors).distinct().take(24).forEach { c ->
                    Box(Modifier.size(32.dp).clip(RoundedCornerShape(6.dp)).background(rgbColor(c)).border(1.dp, cs.outline, RoundedCornerShape(6.dp)).clickable(role = Role.Button) { useColor(c) })
                }
            }
            ColorField("Color", color, { useColor(it) })
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Brush", fontSize = 13.sp)
                listOf(1, 2, 3, 4).forEach { n -> FilterChip(selected = brush == n, onClick = { brush = n }, label = { Text("${n}px") }) }
                Switch(checked = mirror, onCheckedChange = { mirror = it }); Text("Mirror", fontSize = 13.sp)
                Switch(checked = grid, onCheckedChange = { grid = it }); Text("Grid", fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Zoom", fontSize = 13.sp)
                Slider(value = cell, onValueChange = { cell = it }, valueRange = 3f..28f, modifier = Modifier.weight(1f))
            }
            if (tool == Tool.STAMP) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BadgeData.ICONS.keys.forEach { n -> FilterChip(selected = iconName == n, onClick = { iconName = n }, label = { Text(n) }) }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    BadgeData.ICON_SCHEMES.keys.forEach { n -> FilterChip(selected = scheme == n, onClick = { scheme = n }, label = { Text(n) }) }
                }
            }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SmallButton("Canvas size", { showSize = true })
                SmallButton("Clear", { pushUndo(); cur = PixelBadge.blank(cur.w, cur.h); touch() }, color = cs.error)
                SmallButton("Flip left-right", {
                    pushUndo(); val n = cur.copy()
                    for (y in 0 until cur.h) for (x in 0 until cur.w) n.px[y * cur.w + x] = cur.px[y * cur.w + (cur.w - 1 - x)]
                    cur = n; touch()
                })
            }
        }
    }

    if (showSize) AlertDialog(
        onDismissRequest = { showSize = false },
        confirmButton = { TextButton(onClick = { showSize = false }) { Text("Done") } },
        title = { Text("Canvas size: ${cur.w} x ${cur.h}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Add or remove pixels on a side. New pixels are transparent.", fontSize = 13.sp)
                listOf("Left", "Right", "Top", "Bottom").forEach { side ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(side, Modifier.size(56.dp, 20.dp), fontSize = 14.sp)
                        listOf(-5, -1, 1, 5).forEach { d ->
                            SmallButton(if (d > 0) "+$d" else "$d", {
                                pushUndo()
                                cur = when (side) {
                                    "Left" -> cur.resized(d, 0, 0, 0)
                                    "Right" -> cur.resized(0, d, 0, 0)
                                    "Top" -> cur.resized(0, 0, d, 0)
                                    else -> cur.resized(0, 0, 0, d)
                                }
                                touch()
                            })
                        }
                    }
                }
            }
        },
    )
}
