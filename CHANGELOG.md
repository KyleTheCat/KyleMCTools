# Changelog

Newest first. Each section starts with `## <version>`; the release workflow copies the matching section into the GitHub release notes, and the app shows it in About.

## 0.6.1 - 2026-12-04
- Templates are now exact copies of your reference images: choose a design and leave its word as it is, and you get the original picture pixel for pixel (recoloring still works). All 14 new references are included, plus every reference that was left out before (16 Wellsetups, not 10). Editing the word still stretches the badge to fit.
- 20 more designs (160 in total across the 14 styles).

## 0.6.0 - 2026-12-04
- Rank Prefix Editor: full pixel drawing editor (pen, eraser, fill, color picker, line, rectangle, oval, icon stamps, brush size, mirror, undo/redo, zoom, canvas size).
- Badges grow and shrink with the text: Adept shapes (switch "Badge grows and shrinks with the text") and all new templates.
- Export size per rank from 1x to 12x; the font file uses each badge's own height, so wider and taller badges work in chat.
- 14 new template styles from Other_Rank_Template.zip (Wellsetups, Icons v2, Beautiful, Katana Night, Holo, RGB Arctic, Sci-Fi Alert, NX Magma, NX Cyber, NX Racing, NX Graffiti, NX Aqua, MOI, Custom), 10 designs each, with hue/saturation/lightness and text color controls.
- "Save to my gallery" keeps your own badges on the phone; they show under "My badges".

## 0.5.1 - 2026-12-03
- Rank Prefix Editor: template gallery with 50 ready-made badge designs in the Adept style (different names, colors, icons and icon colors: OWNER, ADMIN, MOD, VIP, MVP+, ELITE, LEGEND, KNIGHT, PIRATE, GHOST and more). Every design comes in all four shapes (box, swallowtail flag, pointed flag, waving flag). Tap a badge to add it as a rank, then edit it like any other.

## 0.5.0 - 2026-11-29
- Rank Prefix Editor: make rank badges in the same pixel style as your Adept badge. Four templates (box, swallowtail flag, pointed flag, waving flag).
- Edit the text, text color (solid or gradient), shadow, primary and secondary color, border/base/outline colors (or let them follow automatically), 30 icons, icon colors, icon position, or draw the icon pixel by pixel. Live preview as a badge and in a Minecraft-font chat line.
- Quick styles: pick a hue and a style (normal, vivid, soft, dark, bright, pastel, steel, night). Import your badge maker project (.json).
- Export: badge PNGs, the resource pack part (font file mapping each badge to a character), and prefixes for LuckPerms, TAB or EssentialsX.

## 0.4.1 - 2026-11-28
- DeluxeMenus Editor: edit requirements for the menu (open) and for each item (view, left/right click, shift click, any click). Pick the type (has permission, has money, has item, string equals/contains, regex, string length, number comparisons, JavaScript, is object), negate it with a switch, fill in its settings, add deny commands, mark it optional, and set minimum requirements, stop at success and group-wide commands. Warns when a click requirement has no matching click commands.
- DeluxeMenus Editor: Filler button. Fills every empty slot with one item (one `slots` list), pick a glass pane color or any material, remove it with one tap. Slots you use later leave the filler automatically.

## 0.4.0 - 2026-11-27
- DeluxeMenus Editor: open or create a menu, edit title, open command and size, tap slots on a chest grid to edit items (material, name, lore, amount, click commands), warnings for bad slots and missing [tags], saves the .yml plus the config.yml entry. Settings the editor doesn't know are kept.
- ShopGUI Editor (EconomyShopGUI v6 / Premium v5 layout): edit pages, items, buy/sell prices, names and lore; change all prices by a factor; edit the section (main menu button) file; saves shops/ and sections/ with matching names. Premium keys are kept.
- A YAML reader for plugin configs in core, with friendly errors.

## 0.3.0 - 2026-11-26
- MEG Converter: Blockbench .bbmodel files (single file or a zip) to Bedrock geometry, animations and texture, laid out as input/<modelId>/ for the GeyserModelEngine extension, plus a zip and install notes.
- Version Converter: moves a Java pack between Minecraft 1.13 and 26.2. Rewrites pack.mcmeta (pack_format, or min_format/max_format from format 65), converts model overrides to 1.21.4 item definitions and back, moves armor textures for 1.21.2, and lists everything else that needs a manual check.

## 0.2.0 - 2026-11-25
- Pack Optimizer: lossless PNG compression (palette conversion, metadata removal, best filters), JSON minify, junk-file removal, optional removal of unreferenced textures, before/after size and a report.
- Pack Protector: JSON minify, decoy files, optional asset renaming (Java), self-check that the result still loads, and an honest notes file about what protection can and can't do.
- Works on Java resource packs and Bedrock texture packs (.zip, .mcpack).

## 0.1.1 - 2026-11-25
- New look: near-black theme, bordered cards, status pills.
- Floating bottom navigation: Tools, Activity, About.
- Activity page: your last 50 runs with result, log, open folder and remove.
- About page: your GitHub profile picture, profile and repo links, changelog, and an update notice when a newer release is published.
- New app icon.
- Builds are now signed with one fixed key so new versions install over old ones.

## 0.1.0 - 2026-11-24
- Java to Bedrock converter with Geyser mappings.
- Pack to Nexo / ItemsAdder / Oraxen config generator.
- Swipe-card home, Minecraft font option, light and dark mode.
