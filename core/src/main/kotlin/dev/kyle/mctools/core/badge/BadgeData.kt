package dev.kyle.mctools.core.badge

/**
 * Pixel data for the rank badges. GENERATED from the verified generator; letters A D E P T and the first icon are copied
 * exactly from adept.png, everything else was drawn in the same style.
 */
object BadgeData {
    const val OUTLINE = 0x1F1C34
    const val LIGHT = 0xCEAAED
    const val PRIMARY = 0x9C8BDB
    const val SECONDARY = 0x7864C6
    const val DARK = 0x494182

    /** 5x5 monospaced font: rows separated by '|'. */
    val FONT: Map<Char, String> = mapOf(
        'A' to ".###.|#...#|#####|#...#|#...#",
        'B' to "####.|#...#|####.|#...#|####.",
        'C' to ".####|#....|#....|#....|.####",
        'D' to "####.|#...#|#...#|#...#|####.",
        'E' to "#####|#....|###..|#....|#####",
        'F' to "#####|#....|###..|#....|#....",
        'G' to ".####|#....|#..##|#...#|.###.",
        'H' to "#...#|#...#|#####|#...#|#...#",
        'I' to "#####|..#..|..#..|..#..|#####",
        'J' to "..###|...#.|...#.|#..#.|.##..",
        'K' to "#...#|#..#.|###..|#..#.|#...#",
        'L' to "#....|#....|#....|#....|#####",
        'M' to "#...#|##.##|#.#.#|#...#|#...#",
        'N' to "#...#|##..#|#.#.#|#..##|#...#",
        'O' to ".###.|#...#|#...#|#...#|.###.",
        'P' to "####.|#...#|####.|#....|#....",
        'Q' to ".###.|#...#|#...#|#..##|.####",
        'R' to "####.|#...#|####.|#..#.|#...#",
        'S' to ".####|#....|.###.|....#|####.",
        'T' to "#####|..#..|..#..|..#..|..#..",
        'U' to "#...#|#...#|#...#|#...#|.###.",
        'V' to "#...#|#...#|#...#|.#.#.|..#..",
        'W' to "#...#|#...#|#.#.#|##.##|#...#",
        'X' to "#...#|.#.#.|..#..|.#.#.|#...#",
        'Y' to "#...#|.#.#.|..#..|..#..|..#..",
        'Z' to "#####|...#.|..#..|.#...|#####",
        '0' to ".###.|#..##|#.#.#|##..#|.###.",
        '1' to "..#..|.##..|..#..|..#..|.###.",
        '2' to ".###.|#...#|..##.|.#...|#####",
        '3' to "####.|....#|.###.|....#|####.",
        '4' to "#..#.|#..#.|#####|...#.|...#.",
        '5' to "#####|#....|####.|....#|####.",
        '6' to ".###.|#....|####.|#...#|.###.",
        '7' to "#####|....#|...#.|..#..|..#..",
        '8' to ".###.|#...#|.###.|#...#|.###.",
        '9' to ".###.|#...#|.####|....#|.###.",
        '+' to "..#..|..#..|#####|..#..|..#..",
        '-' to ".....|.....|.###.|.....|.....",
        '.' to ".....|.....|.....|.....|..#..",
        '!' to "..#..|..#..|..#..|.....|..#..",
        ' ' to ".....|.....|.....|.....|.....",
    )

    /** Icons: 8 wide x 7 tall. d=dark m=mid l=light w=highlight, '.' = background shows through. */
    val ICONS: Map<String, List<String>> = linkedMapOf(
        "adept" to listOf("...mm...", "...ll...", "mlwllwlm", "dmmwwmmd", ".mlwwlm.", "llwddwll", "ddd..ddd"),
        "star" to listOf("...lw...", "...ww...", "mlwwwwlm", ".mlwwlm.", ".mlwwlm.", "mlm..mlm", "dd....dd"),
        "crown" to listOf("w..ww..w", "lw.ww.wl", "lwwwwwwl", "mlwwwwlm", "mllllllm", "dmmmmmmd", "dddddddd"),
        "sword" to listOf("......lw", ".....lwl", "....lwl.", "d..lwl..", ".dlwl...", "..dmd...", ".dd.dm.."),
        "shield" to listOf("dmmmmmmd", "mwwlllld", "mwlllllm", "mllllllm", ".mllllm.", "..mllm..", "...dd..."),
        "heart" to listOf(".ll..ll.", "lwwllllm", "lwlllllm", ".llllllm", "..lllmd.", "...lmd..", "....d..."),
        "diamond" to listOf("..lwwl..", ".lwwllm.", "lwwllllm", ".mllllm.", "..mllm..", "...mm...", "....d..."),
        "skull" to listOf("..llll..", ".llllll.", "lld..dlm", "llllllmm", ".lllllm.", "..l.l.m.", "..d.d.d."),
        "flame" to listOf("...ll...", "..lwl...", "..lwll.l", ".lwwlll.", ".lwwllm.", ".llllmm.", "..mmmm.."),
        "bolt" to listOf("....lw..", "...lw...", "..lwwwl.", "....lw..", "...lw...", "..lm....", ".m......"),
        "moon" to listOf("..lwww..", ".lw.....", "lw......", "lw......", "lw......", ".lw....m", "..lmmm.."),
        "sun" to listOf("..m..m..", ".m.ww.m.", "..wwww..", "mwwwwwwm", "..wwww..", ".m.ww.m.", "..m..m.."),
        "leaf" to listOf("....lll.", "...lwwll", "..lwwll.", ".lwwll..", "lwll....", "ld......", "d......."),
        "drop" to listOf("...ww...", "..lwl...", "..lwll..", ".lwllll.", ".lllllm.", ".mlllmm.", "..mmmm.."),
        "pickaxe" to listOf("wlllllll", "lmmllmml", "..mddm..", "...dd...", "...dd...", "...dd...", "...dd..."),
        "key" to listOf(".lll....", "lw.wl...", "l...llll", "lw.wl.ml", ".lll..ml", "........", "........"),
        "book" to listOf("mmmmmmm.", "mllllllm", "mlwwwllm", "mllllllm", "mlwwwllm", "mllllllm", "dmmmmmmd"),
        "note" to listOf("..lllll.", "..lwwwl.", "..l...l.", "..l...l.", ".ll..ll.", "lll.lll.", ".l...l.."),
        "eye" to listOf("........", "..llll..", ".lwddwl.", "lwwddwwl", ".lwddwl.", "..llll..", "........"),
        "ghost" to listOf("..llll..", ".llllll.", ".ld.ldl.", ".llllll.", ".llllll.", ".llllll.", ".l.ll.l."),
        "snow" to listOf("...w....", "w..w..w.", ".w.w.w..", "wwwwwww.", ".w.w.w..", "w..w..w.", "...w...."),
        "anchor" to listOf("...ll...", "..l..l..", "...ll...", ".llllll.", "...ll...", "l..ll..l", ".llllll."),
        "trophy" to listOf("l.llll.l", "llwwlllm", "llwlllmm", ".llllmm.", "..lllm..", "...ll...", "..dddd.."),
        "gift" to listOf("..l..l..", "..lllm..", "mmmwwmmm", "mllwwlll", "mllwwlll", "mllwwlll", "dmmwwmmd"),
        "play" to listOf("........", "mmmmmmmm", "mlwllllm", "mlwwlllm", "mlwllllm", "mmmmmmmm", "........"),
        "hammer" to listOf("..llll..", "..llllm.", "...dm...", "...dm...", "...dm...", "...dm...", "...d...."),
        "lock" to listOf("..llll..", ".l....m.", ".l....m.", "llllllmm", "lllddlmm", "lllddlmm", "mmmmmmmm"),
        "flag" to listOf("dlllll..", "dlwwllm.", "dlllllm.", "dlllm...", "dm......", "d.......", "d......."),
        "clover" to listOf("..ll.ll.", ".llllll.", "..llll..", ".llllll.", "..ll.ll.", "....d...", "...d...."),
        "gem" to listOf("..llll..", ".lwwllm.", "lwwllllm", "lwlllllm", ".lllllm.", "..lllm..", "...mm..."),
        "cat" to listOf("ll....ll", "lll..lll", "llllllll", "ldllllld", "llllllll", ".llmmll.", "..llll.."),
    )

    class IconColors(val d: Int, val m: Int, val l: Int, val w: Int)

    val ICON_SCHEMES: Map<String, IconColors> = linkedMapOf(
        "silver" to IconColors(0x251A18, 0x9A97B9, 0xC5C7DD, 0xF0EEEF),
        "gold" to IconColors(0x4A2E0A, 0xC88C1E, 0xF5C83C, 0xFFF6BE),
        "red" to IconColors(0x3C0A0E, 0xB42832, 0xEB5050, 0xFFBEB4),
        "green" to IconColors(0x0A2D14, 0x329646, 0x64D26E, 0xD2FFC8),
        "blue" to IconColors(0x0A1946, 0x3264C8, 0x64A0F5, 0xD2E6FF),
        "purple" to IconColors(0x280F46, 0x8246BE, 0xB478EB, 0xF0D7FF),
        "cyan" to IconColors(0x08323C, 0x28A0AF, 0x5AD7E1, 0xD2FCFF),
        "orange" to IconColors(0x461E05, 0xD26E1E, 0xFAA03C, 0xFFE1B4),
        "pink" to IconColors(0x460F2D, 0xC85096, 0xF582C3, 0xFFD7F0),
        "obsidian" to IconColors(0x0A0A0E, 0x3C3C50, 0x6E6E8C, 0xAAAAC8),
        "snow" to IconColors(0x6E738C, 0xBEC3D7, 0xEBEEF8, 0xFFFFFF),
    )

    /** Palette styles: saturation scale and lightness shift applied to the purple base. */
    class Style(val id: String, val label: String, val sat: Double, val light: Double)
    val STYLES = listOf(
        Style("normal", "Normal", 1.0, 0.0), Style("vivid", "Vivid", 1.3, -0.02), Style("soft", "Soft", 0.7, 0.05),
        Style("dark", "Dark", 1.0, -0.15), Style("bright", "Bright", 1.15, 0.07), Style("pastel", "Pastel", 0.55, 0.09),
        Style("steel", "Steel", 0.12, 0.0), Style("night", "Night", 0.25, -0.26),
    )

    /** Characters the font can draw. */
    const val CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789+-.! "
}
