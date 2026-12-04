package dev.kyle.mctools.ranks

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kyle.mctools.core.badge.BadgeGallery
import dev.kyle.mctools.core.badge.BadgeShape
import dev.kyle.mctools.core.badge.Rank
import dev.kyle.mctools.core.badge.RankProject
import dev.kyle.mctools.core.badge.TemplateRenderer
import dev.kyle.mctools.ui.SmallButton
import dev.kyle.mctools.ui.cardStyle

private fun slug(text: String): String = text.lowercase().filter { it in 'a'..'z' || it in '0'..'9' }.ifEmpty { "rank" }

/** Ready-made designs: 50 Adept-style ones on four shapes, 14 template styles with 10 designs each, and the badges you saved. */
@Composable
fun GalleryPanel(project: RankProject, onAdd: (Rank) -> Unit, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    var family by remember { mutableStateOf("adept") }
    var shape by remember { mutableStateOf(BadgeShape.BOX) }
    var last by remember { mutableStateOf<String?>(null) }
    var mineRev by remember { mutableIntStateOf(0) }

    val shown: List<Rank> = remember(family, shape, mineRev) {
        when (family) {
            "adept" -> BadgeGallery.specs(shape).map { Rank(slug(it.text), slug(it.text), 10, it) }
            "mine" -> MyGallery.load(ctx)
            else -> TemplateRenderer.designs(family).map { Rank(slug(it.text), slug(it.text), 10, dev.kyle.mctools.core.badge.BadgeSpec(text = it.text), template = it) }
        }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Header("Template gallery", onBack)
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = family == "adept", onClick = { family = "adept" }, label = { Text("Adept (50)") })
                TemplateRenderer.families.forEach { (id, label) -> FilterChip(selected = family == id, onClick = { family = id }, label = { Text("$label (${TemplateRenderer.designs(id).size})") }) }
                FilterChip(selected = family == "mine", onClick = { family = "mine" }, label = { Text("My badges") })
            }
            if (family == "adept") Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BadgeShape.entries.forEach { s -> FilterChip(selected = shape == s, onClick = { shape = s }, label = { Text(s.label) }) }
            }
            Text(
                last ?: if (family == "mine" && shown.isEmpty()) "Nothing saved yet. Open a rank and tap \"Save to my gallery\"." else "Tap a badge to add it to your ranks. You can edit or draw on it afterwards.",
                fontSize = 13.sp, color = if (last != null) cs.primary else cs.onSurfaceVariant,
            )
        }
        LazyColumn(Modifier.weight(1f).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item { Box(Modifier.padding(top = 2.dp)) }
            items(shown.withIndex().toList().chunked(2)) { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { (idx, r) ->
                        Column(
                            Modifier.weight(1f).cardStyle().clickable(role = Role.Button) {
                                val id = project.uniqueId(r.id)
                                onAdd(r.copy(id = id, group = id))
                                last = "Added ${r.group}. Tap again to add another copy."
                            }.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            PixelBadgeImage(remember(r) { r.pixels() }, 140.dp)
                            Text(r.group, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = cs.onSurfaceVariant, maxLines = 1)
                            if (family == "mine") SmallButton("Delete", { MyGallery.remove(ctx, idx); mineRev++ }, color = cs.error)
                        }
                    }
                    if (pair.size == 1) Box(Modifier.weight(1f))
                }
            }
            item { Box(Modifier.padding(bottom = 24.dp)) }
        }
    }
}
