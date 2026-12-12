# CrispType

[简体中文](README.zh-CN.md)

**CrispType** is a lightweight, zero-dependency, client-side Minecraft mod (Fabric & NeoForge) that makes vector TrueType (`.ttf`) and OpenType-CFF (`.otf`) resource pack fonts — as well as high-resolution color emoji bitmap sheets — look razor-sharp at any GUI scale without blurring vanilla pixel fonts.

## Why CrispType?

In vanilla Minecraft:
1. A resource pack's `oversample` value is static in `font/default.json`, so text calibrated for one `guiScale` either blurs or drops thin strokes when the window is resized or set to another `guiScale`.
2. Both `FontTexture` (world text) and `GlyphRenderState` (GUI text) hard-code `FilterMode.NEAREST` with no mipmaps, causing non-integer scaling, floating nameplates, signs, tooltips, and high-res color emojis to shimmer or look aliased.
3. `TrueTypeGlyphProviderDefinition` uses FreeType under the hood (which natively supports OpenType-CFF `.otf` fonts), yet hard-codes `"TrueType".equals(FT_Get_Font_Format(face))`, rejecting `.otf` files such as Adobe Source Han Sans.

## Features

- **Live `guiScale`-synced `oversample`**: Automatically matches vector font oversampling to the active window `guiScale` (`AUTO_GUI_SCALE` 1:1 native crispness or `AUTO_2X_SUPERSAMPLE`), updating FreeType pixel sizes and resetting glyph atlases in under 2 ms on resize — no resource pack or shader reload required.
- **Selective `FilterMode.LINEAR` atlas isolation (GUI & world)**: Allocates dedicated `FilterMode.LINEAR` `FontTexture` pages and GUI samplers exclusively for FreeType vector glyphs and high-resolution colored bitmap sheets (such as 96×96 Fluent Emoji), while keeping vanilla Mojangles and low-res pixel bitmap fonts strictly on `FilterMode.NEAREST`.
- **OpenType-CFF (`.otf`) support**: Unlocks native FreeType `.otf` loading inside standard `"type": "ttf"` font providers.
- **Atlas-safe clamping**: Automatically caps effective pixel height below Minecraft's 256×256 `FontTexture` page ceiling so oversized fonts never fail to stitch.

## Configuration

Generated automatically at `config/crisptype.json`:

```json
{
  "oversampleMode": "AUTO_GUI_SCALE",
  "oversampleMultiplier": 1.0,
  "linearFilterVectorFonts": true,
  "linearFilterHighResColorBitmaps": true,
  "highResColorBitmapMinOversample": 2.0,
  "allowOpenTypeCff": true,
  "autoReloadOnGuiScaleChange": true
}
```

- `oversampleMode`: `AUTO_GUI_SCALE` (default, 1:1 pixel-aligned sharpness), `AUTO_2X_SUPERSAMPLE` (2× supersampling for ultra-smooth scaled world text), or `PACK_DEFAULT` (respects resource pack `oversample`).

## Supported Platforms

- **Minecraft**: 26.3 (planned expansion to additional versions)
- **Loaders**: Fabric (>= 0.20.1, no Fabric API required) and NeoForge (>= 26.3)
- **Side**: Client-only

## Building

```bash
./gradlew :neoforge:test :neoforge:build :fabric:build
```

Built JARs are written to `neoforge/build/libs/` and `fabric/build/libs/`.

## License

Licensed under the **GNU Lesser General Public License v3.0 or later** (LGPL-3.0-or-later). Full license texts are included in [LICENSE](LICENSE) and [COPYING.GPL](COPYING.GPL).
