package dev.kyle.mctools.ranks

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.kyle.mctools.core.Ids
import dev.kyle.mctools.core.ToolException
import dev.kyle.mctools.core.badge.BadgeData
import dev.kyle.mctools.core.badge.BadgePalette
import dev.kyle.mctools.core.badge.BadgeShape
import dev.kyle.mctools.core.badge.BadgeSpec
import dev.kyle.mctools.core.badge.IconColors
import dev.kyle.mctools.core.badge.MakerImport
import dev.kyle.mctools.core.badge.PrefixFormat
import dev.kyle.mctools.core.badge.Rank
import dev.kyle.mctools.core.badge.RankExport
import dev.kyle.mctools.core.badge.RankProject
import dev.kyle.mctools.core.badge.RankProjectJson
import dev.kyle.mctools.ui.EditorIO
import dev.kyle.mctools.ui.ExportResult
import dev.kyle.mctools.ui.KButton
import dev.kyle.mctools.ui.Prefs
import dev.kyle.mctools.ui.SmallButton
import dev.kyle.mctools.ui.cardStyle
import dev.kyle.mctools.ui.openFolder
import dev.kyle.mctools.ui.rememberEnsureOutput
import java.io.File

/** Keeps your ranks on the phone so they are there next time. */
object RankStore {
    private fun file(ctx: Context) = File(ctx.filesDir, "rank_project.json")

    fun load(ctx: Context): RankProject {
        val f = file(ctx)
        if (!f.exists()) return starter()
        return runCatching { RankProjectJson.decode(f.readText()) }.getOrNull() ?: starter()
    }

    fun save(ctx: Context, p: RankProject) { runCatching { file(ctx).writeText(RankProjectJson.encode(p)) } }

    private fun styled(shape: BadgeShape, text: String, hue: Double, style: Int, icon: String, scheme: String): BadgeSpec {
        val st = BadgeData.STYLES[style]
        return BadgeSpec(shape = shape, text = text, palette = BadgePalette.style(hue, st.sat, st.light),
            icon = BadgeData.ICONS[icon]!!, iconName = icon, iconColors = IconColors.scheme(scheme))
    }

    fun starter() = RankProject(
        ranks = listOf(
            Rank("owner", "owner", 100, styled(BadgeShape.BOX, "OWNER", 355.0, 1, "crown", "gold")),
            Rank("admin", "admin", 90, styled(BadgeShape.SWALLOW, "ADMIN", 205.0, 3, "shield", "silver")),
            Rank("member", "member", 10, BadgeSpec(text = "MEMBER", icon = BadgeData.ICONS["heart"]!!, iconName = "heart")),
        ),
    )
}

@Composable
fun RankEditorScreen(prefs: Prefs, onBack: () -> Unit) {
    val ctx = LocalContext.current
    var project by remember { mutableStateOf(RankStore.load(ctx)) }
    var screen by remember { mutableIntStateOf(-1) }   // -1 ranks, -2 export, -3 gallery, 0.. editing that rank
    var drawing by remember { mutableStateOf(false) }
    fun commit(p: RankProject) { project = p; RankStore.save(ctx, p) }
    BackHandler(enabled = drawing) { drawing = false }
    BackHandler(enabled = screen != -1 && !drawing) { screen = -1 }

    when {
        drawing && screen >= 0 && screen < project.ranks.size -> DrawEditor(
            initial = project.ranks[screen].pixels(),
            onDone = { pb -> commit(project.copy(ranks = project.ranks.mapIndexed { i, x -> if (i == screen) x.copy(custom = pb) else x })); drawing = false },
            onCancel = { drawing = false },
        )
        screen >= 0 && screen < project.ranks.size -> RankEditPanel(
            rank = project.ranks[screen], index = screen,
            onChange = { r -> commit(project.copy(ranks = project.ranks.mapIndexed { i, x -> if (i == screen) r else x })) },
            onBack = { screen = -1 },
            onDelete = { commit(project.copy(ranks = project.ranks.filterIndexed { i, _ -> i != screen })); screen = -1 },
            onDraw = { drawing = true },
        )
        screen == -2 -> ExportPanel(project, prefs) { screen = -1 }
        screen == -3 -> GalleryPanel(project, onAdd = { r -> commit(project.copy(ranks = project.ranks + r)) }) { screen = -1 }
        else -> RankListPanel(project, ::commit, onOpen = { screen = it }, onExport = { screen = -2 }, onGallery = { screen = -3 }, onBack = onBack)
    }
}

@Composable
internal fun Header(title: String, onBack: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Row(Modifier.padding(20.dp, 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(cs.surface).clickable(role = Role.Button, onClick = onBack), contentAlignment = Alignment.Center) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
}

private fun newRank(p: RankProject, shape: BadgeShape): Rank {
    val id = p.uniqueId("rank")
    return Rank(id, id, 10, BadgeSpec.forShape(shape).copy(text = "RANK", autoWidth = true))
}

@Composable
private fun RankListPanel(project: RankProject, commit: (RankProject) -> Unit, onOpen: (Int) -> Unit, onExport: () -> Unit, onGallery: () -> Unit, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var message by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf<Int?>(null) }
    var nsText by remember { mutableStateOf(project.namespace) }

    val pick = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) try {
            val text = EditorIO.readText(ctx, uri).second
            val asProject = if (text.contains("\"ranks\"")) RankProjectJson.decode(text) else null
            if (asProject != null && asProject.ranks.isNotEmpty()) {
                var p = project
                for (r in asProject.ranks) { val id = p.uniqueId(r.id); p = p.copy(ranks = p.ranks + r.copy(id = id)) }
                commit(p); message = "Imported ${asProject.ranks.size} rank(s)."
            } else {
                val spec = MakerImport.parse(text)
                if (spec == null) message = "That file isn't a rank project or a badge maker project."
                else {
                    val id = project.uniqueId(spec.text.lowercase().ifBlank { "rank" })
                    commit(project.copy(ranks = project.ranks + Rank(id, id, 10, spec))); message = "Imported \"${spec.text}\" from the badge maker file."
                }
            }
        } catch (e: ToolException) { message = e.userMessage } catch (e: Exception) { message = "Couldn't read that file." }
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Header("Rank Prefix Editor", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Section("Project") {
                Field("Pack namespace (folder name in your pack)", nsText, { t ->
                    nsText = t.lowercase().filter { it in 'a'..'z' || it in '0'..'9' || it == '_' }
                    if (nsText.isNotEmpty()) commit(project.copy(namespace = nsText))
                })
                Text("Badge height in chat", fontSize = 14.sp, color = cs.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(8, 9, 10).forEach { h -> FilterChip(selected = project.glyphHeight == h, onClick = { commit(project.copy(glyphHeight = h)) }, label = { Text("$h") }) }
                }
                Text("Write prefixes for", fontSize = 14.sp, color = cs.onSurfaceVariant)
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrefixFormat.entries.forEach { f ->
                        FilterChip(
                            selected = f in project.formats,
                            onClick = { val next = if (f in project.formats) project.formats - f else project.formats + f; if (next.isNotEmpty()) commit(project.copy(formats = next)) },
                            label = { Text(f.label) },
                        )
                    }
                }
            }
            Text("Ranks (the order decides each badge's character, so set it before you export)", fontSize = 14.sp, color = cs.onSurfaceVariant)
            project.ranks.forEachIndexed { i, r ->
                Column(Modifier.fillMaxWidth().cardStyle().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { onOpen(i) }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PixelBadgeImage(remember(r) { r.pixels() }, 150.dp)
                        Column(Modifier.weight(1f)) {
                            Text(r.group, fontWeight = FontWeight.Bold, maxLines = 1)
                            Text("weight ${r.weight} \u00B7 U+%04X".format(0xE000 + i), color = cs.onSurfaceVariant, fontSize = 13.sp)
                            Text("Tap to edit", color = cs.primary, fontSize = 13.sp)
                        }
                    }
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (i > 0) SmallButton("Up", { commit(project.copy(ranks = project.ranks.toMutableList().also { l -> l.add(i - 1, l.removeAt(i)) })) })
                        if (i < project.ranks.size - 1) SmallButton("Down", { commit(project.copy(ranks = project.ranks.toMutableList().also { l -> l.add(i + 1, l.removeAt(i)) })) })
                        SmallButton("Copy", {
                            val id = project.uniqueId(r.id)
                            commit(project.copy(ranks = project.ranks + r.copy(id = id, group = id)))
                        })
                        SmallButton("Delete", { confirmDelete = i }, color = cs.error)
                    }
                }
            }
            Text("Add a rank", fontSize = 14.sp, color = cs.onSurfaceVariant)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BadgeShape.entries.forEach { s -> SmallButton("+ ${s.label}", { commit(project.copy(ranks = project.ranks + newRank(project, s))) }) }
            }
            SmallButton("Template gallery (Adept + 14 styles, 210 designs)", onGallery)
            SmallButton("Import a badge maker or rank project (.json)", { pick.launch(arrayOf("*/*")) })
            message?.let { Text(it, color = cs.primary, fontSize = 14.sp) }
            KButton("Export", onExport, Modifier.fillMaxWidth(), enabled = project.ranks.isNotEmpty())
            Box(Modifier.size(24.dp))
        }
    }

    confirmDelete?.let { i ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Delete this rank?") },
            text = { Text("${project.ranks.getOrNull(i)?.group ?: "This rank"} will be removed from the project.") },
            confirmButton = { TextButton(onClick = { commit(project.copy(ranks = project.ranks.filterIndexed { x, _ -> x != i })); confirmDelete = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("Keep") } },
        )
    }
}

@Composable
private fun ExportPanel(project: RankProject, prefs: Prefs, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val cs = MaterialTheme.colorScheme
    var saved by remember { mutableStateOf<ExportResult?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    val ensureOutput = rememberEnsureOutput(prefs)
    val files = remember(project) { RankExport.files(project) }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Header("Export", onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Section("What you get") {
                Text("${project.ranks.size} rank badge(s) as 80x16 PNG, and the pack part that turns them into characters:", color = cs.onSurfaceVariant, fontSize = 14.sp)
                files.keys.forEach { Text("- $it", fontSize = 14.sp) }
            }
            Section("Characters") {
                project.ranks.forEachIndexed { i, r -> Text("${r.group}  =  U+%04X".format(0xE000 + i), fontSize = 14.sp) }
                Text("Keep this order. Adding ranks at the end is safe.", color = cs.onSurfaceVariant, fontSize = 13.sp)
            }
            Section("Good to know") {
                Text("Add the pack part to your server resource pack and re-send it. The font file is merged with other packs, so the normal font stays.", fontSize = 14.sp)
                Text("Bedrock players (Geyser) don't see these characters. Give them a text prefix too.", fontSize = 14.sp)
            }
            KButton("Save to output folder", {
                ensureOutput {
                    try {
                        saved = EditorIO.saveBytes(ctx, prefs.outputTree, "RankPrefixEditor", "Rank Prefix Editor", "ranks", files,
                            "Exported ${project.ranks.size} rank badge(s)", "rank project")
                        message = null
                    } catch (e: ToolException) { message = e.userMessage } catch (e: Exception) { message = "Couldn't save: ${e.message}" }
                }
            }, Modifier.fillMaxWidth(), enabled = project.ranks.isNotEmpty())
            message?.let { Text(it, color = cs.error) }
            saved?.let { r ->
                Column(Modifier.fillMaxWidth().cardStyle().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Saved", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                    Text(r.displayPath, color = cs.onSurfaceVariant, fontSize = 14.sp)
                    KButton("Open output folder", { openFolder(ctx, r.folderUri, r.displayPath) }, Modifier.fillMaxWidth(), primary = false)
                }
            }
            Box(Modifier.size(24.dp))
        }
    }
}
