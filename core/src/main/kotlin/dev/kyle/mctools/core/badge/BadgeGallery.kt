package dev.kyle.mctools.core.badge

/**
 * 50 ready-made badge designs in the Adept style: different names, colors, icons and icon colors.
 * Each design works on all four shapes (box and the three flags), so the gallery is 50 x 4 badges.
 * Every text is 8 letters or fewer so it fits the flags too.
 */
object BadgeGallery {
    class Design(
        val name: String,
        val hue: Double,
        val style: Int,
        val icon: String,
        val scheme: String,
        val textTop: Int = 0xFFFFFF,
        val textBottom: Int = textTop,
        val gradient: Boolean = false,
    ) {
        fun spec(shape: BadgeShape): BadgeSpec {
            val st = BadgeData.STYLES[style]
            return BadgeSpec(
                shape = shape, text = name, palette = BadgePalette.style(hue, st.sat, st.light),
                textTop = textTop, textBottom = textBottom, textGradient = gradient,
                icon = BadgeData.ICONS.getValue(icon), iconName = icon, iconColors = IconColors.scheme(scheme), autoWidth = true,
            )
        }
    }

    private const val GOLD = 0xFFDE5C
    private const val ICE = 0xC8F6FF
    private const val PINK = 0xFF96D2

    val DESIGNS: List<Design> = listOf(
        Design("OWNER", 355.0, 1, "crown", "gold"),
        Design("CO-OWNER", 15.0, 3, "crown", "silver"),
        Design("ADMIN", 205.0, 3, "shield", "silver"),
        Design("ADMIN+", 225.0, 1, "shield", "gold", GOLD),
        Design("SR MOD", 30.0, 0, "hammer", "orange"),
        Design("MOD", 145.0, 0, "shield", "green"),
        Design("HELPER", 175.0, 0, "heart", "cyan"),
        Design("SUPPORT", 195.0, 2, "key", "blue"),
        Design("DEV", 252.0, 7, "bolt", "cyan", ICE),
        Design("BUILDER", 35.0, 0, "hammer", "orange"),
        Design("YOUTUBE", 355.0, 1, "play", "red"),
        Design("TWITCH", 270.0, 1, "play", "purple"),
        Design("STREAMER", 285.0, 4, "eye", "pink", PINK),
        Design("PARTNER", 190.0, 4, "gem", "cyan"),
        Design("DONOR", 45.0, 4, "gift", "gold"),
        Design("VIP", 50.0, 1, "star", "gold", GOLD),
        Design("VIP+", 40.0, 1, "star", "gold", GOLD, 0xFFFFFF, true),
        Design("MVP", 215.0, 1, "diamond", "blue"),
        Design("MVP+", 280.0, 1, "diamond", "purple"),
        Design("ELITE", 130.0, 1, "flame", "silver", GOLD),
        Design("LEGEND", 25.0, 1, "trophy", "gold"),
        Design("CHAMPION", 48.0, 0, "trophy", "gold"),
        Design("TITAN", 235.0, 3, "hammer", "obsidian"),
        Design("KNIGHT", 215.0, 6, "sword", "silver"),
        Design("WARRIOR", 5.0, 0, "sword", "red"),
        Design("VIKING", 20.0, 3, "anchor", "silver"),
        Design("PIRATE", 0.0, 7, "skull", "snow"),
        Design("PRO", 195.0, 0, "bolt", "cyan"),
        Design("MASTER", 270.0, 3, "book", "gold", GOLD),
        Design("EXPERT", 160.0, 0, "eye", "green"),
        Design("ADEPT", 253.0, 0, "adept", "silver"),
        Design("NOVICE", 120.0, 5, "leaf", "green", 0x24203A),
        Design("MEMBER", 210.0, 2, "heart", "silver"),
        Design("GUEST", 220.0, 6, "key", "silver"),
        Design("NEWBIE", 100.0, 5, "clover", "green", 0x24203A),
        Design("LUCKY", 135.0, 4, "clover", "gold"),
        Design("GHOST", 250.0, 7, "ghost", "snow", ICE),
        Design("REAPER", 275.0, 7, "skull", "purple"),
        Design("SHADOW", 260.0, 7, "moon", "silver"),
        Design("NIGHT", 235.0, 7, "moon", "gold", GOLD),
        Design("SOLAR", 40.0, 4, "sun", "gold"),
        Design("FROST", 195.0, 5, "snow", "snow", 0x24203A),
        Design("AQUA", 185.0, 0, "drop", "cyan"),
        Design("EMBER", 15.0, 3, "flame", "orange"),
        Design("THUNDER", 55.0, 1, "bolt", "gold"),
        Design("NATURE", 110.0, 0, "leaf", "green"),
        Design("ROYAL", 270.0, 1, "crown", "gold", GOLD),
        Design("BARD", 310.0, 2, "note", "pink"),
        Design("LOVE", 335.0, 5, "heart", "pink", 0x24203A),
        Design("GEM", 160.0, 1, "gem", "green"),
    )

    fun specs(shape: BadgeShape): List<BadgeSpec> = DESIGNS.map { it.spec(shape) }
}
