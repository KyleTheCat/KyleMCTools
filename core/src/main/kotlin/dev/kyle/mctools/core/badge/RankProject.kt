package dev.kyle.mctools.core.badge

import dev.kyle.mctools.core.Ids
import dev.kyle.mctools.core.Js
import dev.kyle.mctools.core.arr
import dev.kyle.mctools.core.num
import dev.kyle.mctools.core.obj
import dev.kyle.mctools.core.str
import kotlinx.serialization.json.*

enum class PrefixMode(val label: String) { IMAGE("Image only"), IMAGE_TEXT("Image + text") }
enum class PrefixFormat(val label: String) { LUCKPERMS("LuckPerms"), TAB("TAB"), ESSENTIALS("EssentialsX") }

data class Rank(
    val id: String,
    val group: String,
    val weight: Int,
    val spec: BadgeSpec,
    val mode: PrefixMode = PrefixMode.IMAGE,
    val extraText: String = "",
    val extraColor: Int = 0xFFFFFF,
    /** Set: the badge comes from a template picture instead of [spec]. */
    val template: TemplateSpec? = null,
    /** Set: the badge was drawn or edited by hand; these pixels are used as they are. */
    val custom: PixelBadge? = null,
    /** Pixel size of the exported PNG: 1 to 12 times the base size. */
    val exportScale: Int = 1,
) {
    /** The badge as pixels, whichever way it was made. */
    fun pixels(): PixelBadge = custom ?: template?.pixels() ?: spec.pixels()

    /** Glyph height in chat for this badge (the 16 px classic badge is [glyphHeight]). */
    fun displayHeight(glyphHeight: Int): Int = maxOf(4, ColorMath.rint(pixels().h * glyphHeight / 16.0))
}

data class RankProject(
    val namespace: String = "ranks",
    val formats: Set<PrefixFormat> = setOf(PrefixFormat.LUCKPERMS),
    /** Height of the glyph in chat, in GUI pixels (the 16 px badge is drawn at half size by default). */
    val glyphHeight: Int = 8,
    val ranks: List<Rank> = emptyList(),
) {
    fun uniqueId(base: String): String {
        val used = ranks.map { it.id }.toMutableSet()
        return Ids.unique(Ids.slug(base), used)
    }
}

object RankProjectJson {
    private fun hex(c: Int) = ColorMath.hex(c)
    private fun JsonObject.color(key: String, def: Int): Int = str(key)?.let { ColorMath.parse(it) } ?: def
    private fun JsonObject.bool(key: String, def: Boolean): Boolean = (this[key] as? JsonPrimitive)?.booleanOrNull ?: def

    fun specToJson(s: BadgeSpec): JsonObject = buildJsonObject {
        put("shape", s.shape.name); put("text", s.text)
        putJsonObject("palette") {
            put("primary", hex(s.palette.primary)); put("secondary", hex(s.palette.secondary)); put("light", hex(s.palette.light))
            put("dark", hex(s.palette.dark)); put("outline", hex(s.palette.outline))
        }
        put("autoBorder", s.autoBorder)
        put("textTop", hex(s.textTop)); put("textBottom", hex(s.textBottom)); put("textGradient", s.textGradient)
        put("shadow", s.shadow)
        s.shadowColor?.let { put("shadowColor", hex(it)) }
        putJsonArray("icon") { s.icon.forEach { add(it) } }
        put("iconName", s.iconName)
        putJsonObject("iconColors") { put("d", hex(s.iconColors.d)); put("m", hex(s.iconColors.m)); put("l", hex(s.iconColors.l)); put("w", hex(s.iconColors.w)) }
        put("iconOffsetX", s.iconOffsetX); put("autoWidth", s.autoWidth)
    }

    fun specFromJson(o: JsonObject): BadgeSpec {
        val d = BadgeSpec()
        val p = o.obj("palette")
        val pal = if (p == null) d.palette else BadgePalette(
            p.color("primary", d.palette.primary), p.color("secondary", d.palette.secondary), p.color("light", d.palette.light),
            p.color("dark", d.palette.dark), p.color("outline", d.palette.outline),
        )
        val ic = o.obj("iconColors")
        val iconArr = o.arr("icon")
        val icon = when {
            iconArr == null -> d.icon
            iconArr.isEmpty() -> emptyList()
            else -> iconArr.mapNotNull { e -> (e as? JsonPrimitive)?.takeIf { it.isString }?.content }
                .takeIf { rows -> rows.size == 7 && rows.all { r -> r.length == 8 } } ?: d.icon
        }
        return BadgeSpec(
            shape = runCatching { BadgeShape.valueOf(o.str("shape") ?: "BOX") }.getOrDefault(BadgeShape.BOX),
            text = o.str("text") ?: d.text, palette = pal, autoBorder = o.bool("autoBorder", false),
            textTop = o.color("textTop", d.textTop), textBottom = o.color("textBottom", d.textBottom), textGradient = o.bool("textGradient", false),
            shadow = o.bool("shadow", true), shadowColor = o.str("shadowColor")?.let { ColorMath.parse(it) },
            icon = icon, iconName = o.str("iconName") ?: d.iconName,
            iconColors = if (ic == null) d.iconColors else IconColors(ic.color("d", d.iconColors.d), ic.color("m", d.iconColors.m), ic.color("l", d.iconColors.l), ic.color("w", d.iconColors.w)),
            iconOffsetX = o["iconOffsetX"].num()?.toInt() ?: 0,
            autoWidth = o.bool("autoWidth", false),
        )
    }

    fun templateToJson(s: TemplateSpec): JsonObject = buildJsonObject {
        put("art", s.art); put("text", s.text); put("hueShift", s.hueShift); put("saturation", s.saturation); put("lightness", s.lightness)
        s.textTop?.let { put("textTop", hex(it)) }; s.textBottom?.let { put("textBottom", hex(it)) }
        put("shadow", s.shadow); s.shadowColor?.let { put("shadowColor", hex(it)) }
    }

    fun templateFromJson(o: JsonObject): TemplateSpec? {
        val art = o.str("art") ?: return null
        if (TemplateData.ARTS.none { it.id == art }) return null
        return TemplateSpec(
            art = art, text = o.str("text") ?: "RANK", hueShift = o["hueShift"].num() ?: 0.0, saturation = o["saturation"].num() ?: 1.0,
            lightness = o["lightness"].num() ?: 0.0, textTop = o.str("textTop")?.let { ColorMath.parse(it) }, textBottom = o.str("textBottom")?.let { ColorMath.parse(it) },
            shadow = o.bool("shadow", true), shadowColor = o.str("shadowColor")?.let { ColorMath.parse(it) },
        )
    }

    fun customToJson(b: PixelBadge): JsonObject = buildJsonObject { put("w", b.w); put("h", b.h); put("rle", PixelBadge.encode(b)) }

    fun customFromJson(o: JsonObject): PixelBadge? {
        val w = o["w"].num()?.toInt() ?: return null
        val h = o["h"].num()?.toInt() ?: return null
        return PixelBadge.decode(w, h, o.str("rle") ?: return null)
    }

    fun rankToJson(r: Rank): JsonObject = buildJsonObject {
        put("id", r.id); put("group", r.group); put("weight", r.weight); put("mode", r.mode.name)
        put("extraText", r.extraText); put("extraColor", hex(r.extraColor)); put("badge", specToJson(r.spec))
        r.template?.let { put("template", templateToJson(it)) }
        r.custom?.let { put("custom", customToJson(it)) }
        put("exportScale", r.exportScale)
    }

    fun rankFromJson(r: JsonObject, id: String): Rank {
        val group = r.str("group") ?: "group"
        return Rank(
            id, group, r["weight"].num()?.toInt() ?: 0, r.obj("badge")?.let { specFromJson(it) } ?: BadgeSpec(),
            runCatching { PrefixMode.valueOf(r.str("mode") ?: "IMAGE") }.getOrDefault(PrefixMode.IMAGE),
            r.str("extraText") ?: "", r.color("extraColor", 0xFFFFFF),
            template = r.obj("template")?.let { templateFromJson(it) },
            custom = r.obj("custom")?.let { customFromJson(it) },
            exportScale = (r["exportScale"].num()?.toInt() ?: 1).coerceIn(1, PixelBadge.MAX_SCALE),
        )
    }

    fun encode(p: RankProject): String = Js.write(
        buildJsonObject {
            put("version", 1); put("namespace", p.namespace); put("glyphHeight", p.glyphHeight)
            putJsonArray("formats") { p.formats.forEach { add(it.name) } }
            putJsonArray("ranks") {
                for (r in p.ranks) add(rankToJson(r))
            }
        },
    )

    /** Reads a saved project. Anything missing or damaged falls back to defaults; null only if the text isn't JSON. */
    fun decode(text: String): RankProject? {
        val o = Js.parseObject(text) ?: return null
        val ranks = ArrayList<Rank>()
        val used = HashSet<String>()
        for (el in o.arr("ranks") ?: JsonArray(emptyList())) {
            val r = el as? JsonObject ?: continue
            val group = r.str("group") ?: "group"
            val id = Ids.unique(Ids.slug(r.str("id") ?: group), used)
            ranks += rankFromJson(r, id)
        }
        val formats = o.arr("formats")?.mapNotNull { e -> runCatching { PrefixFormat.valueOf((e as JsonPrimitive).content) }.getOrNull() }?.toSet()
            ?.takeIf { it.isNotEmpty() } ?: setOf(PrefixFormat.LUCKPERMS)
        return RankProject(o.str("namespace") ?: "ranks", formats, (o["glyphHeight"].num()?.toInt() ?: 8).coerceIn(6, 16), ranks)
    }
}

/** Reads a project file from the badge maker the user already has (adept_project.json style). */
object MakerImport {
    fun parse(text: String): BadgeSpec? {
        val o = Js.parseObject(text) ?: return null
        if (o.str("text") == null && o["gradient"] == null) return null
        fun c(el: JsonElement?): Int? = (el as? JsonPrimitive)?.contentOrNull?.let { ColorMath.parse(it) }
        val grad = o.obj("gradient")?.arr("colors")
        val gradOn = (o["gradientEnabled"] as? JsonPrimitive)?.booleanOrNull == true
        val primary = c(grad?.getOrNull(0)) ?: BadgeData.PRIMARY
        val secondary = if (gradOn) c(grad?.getOrNull(1)) else null
        val pal = if (secondary != null) BadgePalette.fromPrimarySecondary(primary, secondary) else BadgePalette.fromPrimary(primary)
        val tgOn = (o["textGradientEnabled"] as? JsonPrimitive)?.booleanOrNull == true
        val tg = o.obj("textGradient")?.arr("colors")
        val textColor = c(o["textColor"]) ?: 0xFFFFFF
        val shadowOn = (o["shadowEnabled"] as? JsonPrimitive)?.booleanOrNull != false
        val shadow = c(o["shadowColor"])
        val showIcon = (o["showIcon"] as? JsonPrimitive)?.booleanOrNull != false
        return BadgeSpec(
            shape = BadgeShape.BOX, text = (o.str("text") ?: "RANK").uppercase().filter { it in BadgeData.CHARS }.take(10),
            palette = pal, autoBorder = true,
            textTop = if (tgOn) c(tg?.getOrNull(0)) ?: textColor else textColor, textBottom = if (tgOn) c(tg?.getOrNull(1)) ?: textColor else textColor,
            textGradient = tgOn, shadow = shadowOn, shadowColor = shadow?.takeIf { it != pal.outline },
            icon = if (showIcon) BadgeData.ICONS["adept"]!! else emptyList(), iconName = if (showIcon) "adept" else "none",
        )
    }
}
