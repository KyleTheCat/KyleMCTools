package dev.kyle.mctools.core.badge

import dev.kyle.mctools.core.Js
import dev.kyle.mctools.core.Yaml
import kotlinx.serialization.json.*
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Builds the files a server needs: badge PNGs, the font file that maps them to characters, and prefix configs. */
object RankExport {
    /** Private-use characters: the first rank is U+E000, the next U+E001 ... */
    fun glyph(index: Int): Char = (0xE000 + index).toChar()

    /**
     * Prefix text with '&' color codes. The glyph starts with &f because a bitmap glyph is tinted by the text color,
     * so white shows the badge in its own colors.
     */
    fun prefix(r: Rank, index: Int): String {
        val g = glyph(index)
        return when (r.mode) {
            PrefixMode.IMAGE -> "&f$g&r "
            PrefixMode.IMAGE_TEXT -> "&f$g &#%06X%s&r ".format(r.extraColor and 0xFFFFFF, r.extraText.trim())
        }
    }

    fun luckPerms(p: RankProject): String = buildString {
        appendLine("# LuckPerms: paste into the console. The groups must exist (/lp creategroup <name>).")
        appendLine("# Each prefix starts with a private-use character (the badge). If your console can't paste it, use the TAB or EssentialsX files or /lp editor.")
        for ((i, r) in p.ranks.withIndex()) appendLine("/lp group ${r.group} meta setprefix ${r.weight} \"${prefix(r, i)}\"")
    }

    fun tab(p: RankProject): String {
        val m = LinkedHashMap<String, Any?>()
        for ((i, r) in p.ranks.withIndex()) m[r.group] = linkedMapOf("tabprefix" to prefix(r, i), "tagprefix" to prefix(r, i))
        return Yaml.dump(m, "TAB: merge into plugins/TAB/groups.yml. Group names must match your permission groups.")
    }

    fun essentials(p: RankProject): String {
        val groups = LinkedHashMap<String, Any?>()
        for ((i, r) in p.ranks.withIndex()) groups[r.group] = prefix(r, i) + "{DISPLAYNAME}&7:&r {MESSAGE}"
        return Yaml.dump(linkedMapOf("chat" to linkedMapOf("group-formats" to groups)), "EssentialsX chat: merge into plugins/Essentials/config.yml (needs EssentialsXChat).")
    }

    fun fontJson(p: RankProject): String = Js.write(
        buildJsonObject {
            putJsonArray("providers") {
                for ((i, r) in p.ranks.withIndex()) add(
                    buildJsonObject {
                        put("type", "bitmap")
                        put("file", "${p.namespace}:font/${r.id}.png")
                        val height = r.displayHeight(p.glyphHeight)
                        put("ascent", minOf(height - 1, ColorMath.rint(height * 7 / 8.0)))
                        put("height", height)
                        putJsonArray("chars") { add(glyph(i).toString()) }
                    },
                )
            }
        },
    )

    fun png(r: Rank): ByteArray = PngWriter.encode(r.pixels(), r.exportScale)

    /** The part of a resource pack that adds the badges: assets/minecraft/font/default.json + the PNGs. */
    fun packPart(p: RankProject): ByteArray {
        val bos = ByteArrayOutputStream()
        ZipOutputStream(bos).use { z ->
            fun put(path: String, bytes: ByteArray) { z.putNextEntry(ZipEntry(path)); z.write(bytes); z.closeEntry() }
            put("assets/minecraft/font/default.json", fontJson(p).toByteArray(Charsets.UTF_8))
            for (r in p.ranks) put("assets/${p.namespace}/textures/font/${r.id}.png", png(r))
        }
        return bos.toByteArray()
    }

    /** Every file of an export, by relative path. */
    fun files(p: RankProject): Map<String, ByteArray> {
        val m = LinkedHashMap<String, ByteArray>()
        for (r in p.ranks) m["rank_badges/${r.id}.png"] = png(r)
        m["resourcepack_part.zip"] = packPart(p)
        if (PrefixFormat.LUCKPERMS in p.formats) m["prefix_commands.txt"] = luckPerms(p).toByteArray(Charsets.UTF_8)
        if (PrefixFormat.TAB in p.formats) m["tab_groups.yml"] = tab(p).toByteArray(Charsets.UTF_8)
        if (PrefixFormat.ESSENTIALS in p.formats) m["essentials_chat.yml"] = essentials(p).toByteArray(Charsets.UTF_8)
        m["rank_project.json"] = RankProjectJson.encode(p).toByteArray(Charsets.UTF_8)
        m["README.txt"] = readme(p).toByteArray(Charsets.UTF_8)
        return m
    }

    fun readme(p: RankProject): String = buildString {
        appendLine("KyleMCTools - rank badges")
        appendLine()
        appendLine("1. Add resourcepack_part.zip's contents to your server resource pack (assets/minecraft/font/default.json is MERGED with other packs'")
        appendLine("   font files, so it won't remove the normal font). Re-upload the pack and restart or re-send it to players.")
        appendLine("2. Apply the prefixes with the file for your plugin (prefix_commands.txt, tab_groups.yml or essentials_chat.yml).")
        appendLine("3. Join and check the chat. A badge shows in its own colors because each prefix starts with &f.")
        appendLine()
        appendLine("Characters used: " + p.ranks.withIndex().joinToString { (i, r) -> "${r.group} = U+%04X".format(0xE000 + i) })
        appendLine("Keep the order of ranks stable: each badge is tied to its character. Adding ranks at the end is safe.")
        appendLine("Glyph height: ${p.glyphHeight} for a 16 px tall badge; other heights scale with it. Wider badges (longer words) are drawn wider.")
        appendLine("Image sizes: " + p.ranks.joinToString { r -> val b = r.pixels(); "${r.group} ${b.w * r.exportScale}x${b.h * r.exportScale} (${r.exportScale}x)" })
        appendLine("Bedrock players (Geyser) don't see Java font glyphs; give them a text prefix too.")
    }
}
