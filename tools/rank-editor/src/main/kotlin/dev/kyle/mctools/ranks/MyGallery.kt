package dev.kyle.mctools.ranks

import android.content.Context
import dev.kyle.mctools.core.badge.Rank
import dev.kyle.mctools.core.badge.RankProject
import dev.kyle.mctools.core.badge.RankProjectJson
import java.io.File

/** Badges you saved from the editor. They stay on the phone and can be added to any project. */
object MyGallery {
    private fun file(ctx: Context) = File(ctx.filesDir, "my_badges.json")

    fun load(ctx: Context): List<Rank> {
        val f = file(ctx)
        if (!f.exists()) return emptyList()
        return runCatching { RankProjectJson.decode(f.readText())?.ranks }.getOrNull() ?: emptyList()
    }

    fun save(ctx: Context, list: List<Rank>) { runCatching { file(ctx).writeText(RankProjectJson.encode(RankProject(ranks = list))) } }

    fun add(ctx: Context, r: Rank) = save(ctx, load(ctx) + r)

    fun remove(ctx: Context, index: Int) = save(ctx, load(ctx).filterIndexed { i, _ -> i != index })
}
