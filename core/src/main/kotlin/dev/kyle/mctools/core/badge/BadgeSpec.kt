package dev.kyle.mctools.core.badge

enum class BadgeShape(val label: String, val maxLetters: Int) {
    BOX("Box", 10), SWALLOW("Swallowtail", 8), POINT("Pointed", 8), WAVE("Waving", 8),
}

class IconColors(val d: Int, val m: Int, val l: Int, val w: Int) {
    fun of(ch: Char): Int? = when (ch) { 'd' -> d; 'm' -> m; 'l' -> l; 'w' -> w; else -> null }
    fun with(ch: Char, c: Int) = when (ch) {
        'd' -> IconColors(c, m, l, w); 'm' -> IconColors(d, c, l, w); 'l' -> IconColors(d, m, c, w); else -> IconColors(d, m, l, c)
    }
    override fun equals(other: Any?) = other is IconColors && d == other.d && m == other.m && l == other.l && w == other.w
    override fun hashCode() = ((d * 31 + m) * 31 + l) * 31 + w
    companion object {
        val SILVER = scheme("silver")
        fun scheme(id: String): IconColors = BadgeData.ICON_SCHEMES[id]!!.let { IconColors(it.d, it.m, it.l, it.w) }
    }
}

/** Everything that defines one badge. Colors are 0xRRGGBB. */
data class BadgeSpec(
    val shape: BadgeShape = BadgeShape.BOX,
    val text: String = "ADEPT",
    val palette: BadgePalette = BadgePalette.ADEPT,
    /** true: light/dark/outline follow primary and secondary automatically. */
    val autoBorder: Boolean = false,
    val textTop: Int = 0xFFFFFF,
    val textBottom: Int = 0xFFFFFF,
    val textGradient: Boolean = false,
    val shadow: Boolean = true,
    /** null = use the outline color. */
    val shadowColor: Int? = null,
    /** 7 rows of 8 characters (d m l w .). Empty = no icon. */
    val icon: List<String> = BadgeData.ICONS["adept"]!!,
    val iconName: String = "adept",
    val iconColors: IconColors = IconColors.SILVER,
    /** Icon position on a flag (the box tile has no room to move it). */
    val iconOffsetX: Int = 0,
    /** true: the badge is as wide as the text needs (short word = short badge). false: the classic 80x16. */
    val autoWidth: Boolean = false,
) {
    /** The palette actually drawn (applies [autoBorder]). */
    fun resolved(): BadgePalette = if (autoBorder) BadgePalette.fromPrimarySecondary(palette.primary, palette.secondary) else palette

    fun cleanText(): String = text.uppercase().filter { it in BadgeData.CHARS }.take(if (autoWidth) BadgeRenderer.MAX_AUTO_LETTERS else shape.maxLetters)

    fun letterLimit(): Int = if (autoWidth) BadgeRenderer.MAX_AUTO_LETTERS else BadgeRenderer.maxLetters(shape)

    fun pixels(): PixelBadge = if (autoWidth) BadgeRenderer.renderAuto(this) else PixelBadge(BadgeRenderer.W, BadgeRenderer.H, BadgeRenderer.render(this))

    companion object {
        fun adept() = BadgeSpec()
        fun forShape(shape: BadgeShape) = BadgeSpec(shape = shape, text = "ADEPT")
    }
}
