package dev.kyle.mctools

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.kyle.mctools.geyser.GeyserConverterScreen
import dev.kyle.mctools.menus.DeluxeMenusEditorScreen
import dev.kyle.mctools.meg.MegConverterScreen
import dev.kyle.mctools.optimizer.PackOptimizerScreen
import dev.kyle.mctools.pluginconfig.PluginConfigScreen
import dev.kyle.mctools.protector.PackProtectorScreen
import dev.kyle.mctools.ranks.RankEditorScreen
import dev.kyle.mctools.shop.ShopEditorScreen
import dev.kyle.mctools.version.VersionConverterScreen
import dev.kyle.mctools.ui.KButton
import dev.kyle.mctools.ui.KyleTheme
import dev.kyle.mctools.ui.Prefs

@Composable
fun KyleApp(prefs: Prefs) {
    var theme by remember { mutableStateOf(prefs.theme) }
    var font by remember { mutableStateOf(prefs.font) }
    var open by remember { mutableStateOf<ToolId?>(null) }
    var tab by remember { mutableStateOf(Tab.TOOLS) }
    var gh by remember { mutableStateOf(GitHubState()) }
    LaunchedEffect(Unit) { gh = GitHub.load(AppConfig.owner, AppConfig.repo) }

    KyleTheme(theme, font) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            BackHandler(enabled = open != null || tab != Tab.TOOLS) { if (open != null) open = null else tab = Tab.TOOLS }
            AnimatedContent(
                targetState = open,
                transitionSpec = { (fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.96f)) togetherWith fadeOut(tween(150)) },
                label = "screen",
            ) { tool ->
                when (tool) {
                    null -> Box(Modifier.fillMaxSize()) {
                        Crossfade(targetState = tab, label = "tab") { t ->
                            when (t) {
                                Tab.TOOLS -> HomeScreen(
                                    prefs = prefs, theme = theme, font = font,
                                    onTheme = { theme = it; prefs.theme = it },
                                    onFont = { font = it; prefs.font = it },
                                    onOpen = { open = it },
                                )
                                Tab.ACTIVITY -> ActivityScreen()
                                Tab.ABOUT -> AboutScreen(gh)
                            }
                        }
                        FloatingNav(
                            selected = tab, onSelect = { tab = it }, updateDot = availableUpdate(gh) != null,
                            modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 16.dp),
                        )
                    }
                    ToolId.GEYSER -> GeyserConverterScreen(prefs) { open = null }
                    ToolId.PLUGIN -> PluginConfigScreen(prefs) { open = null }
                    ToolId.OPTIMIZER -> PackOptimizerScreen(prefs) { open = null }
                    ToolId.PROTECTOR -> PackProtectorScreen(prefs) { open = null }
                    ToolId.MEG -> MegConverterScreen(prefs) { open = null }
                    ToolId.VERSION -> VersionConverterScreen(prefs) { open = null }
                    ToolId.MENUS -> DeluxeMenusEditorScreen(prefs) { open = null }
                    ToolId.SHOP -> ShopEditorScreen(prefs) { open = null }
                    ToolId.RANKS -> RankEditorScreen(prefs) { open = null }
                    else -> ComingSoon(tool) { open = null }
                }
            }
        }
    }
}

@Composable
private fun ComingSoon(tool: ToolId, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(tool.title, style = MaterialTheme.typography.headlineMedium)
        Text(tool.subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Coming in build phase ${tool.phase}.", style = MaterialTheme.typography.titleMedium)
        KButton("Back to tools", onBack, Modifier.fillMaxWidth())
    }
}
