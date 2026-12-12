# CrispType

[English](README.md)

**CrispType** 是一款轻量、零前置依赖的纯客户端 Minecraft 模组（同时支持 Fabric 与 NeoForge），让矢量 TrueType（`.ttf`）与 OpenType-CFF（`.otf`）字体资源包以及高分辨率彩色 Emoji 图集在任意 GUI 缩放倍率下都清晰锐利，同时严格保持原版像素字体的点阵质感。

## 解决的问题

在原版 Minecraft 中：
1. 字体资源包里的 `oversample` 必须写死在 `font/default.json` 中，一旦玩家切换不同 `guiScale` 或调整窗口尺寸，字形便会出现发虚或笔画粗细不均。
2. 原版 `FontTexture`（世界文字）与 `GlyphRenderState`（GUI 文字）均硬编码采用 `FilterMode.NEAREST` 邻近采样，导致矢量字体与高分彩色 Emoji 在界面、告示牌、头顶名牌及缩放提示框下容易出现锯齿、断笔或闪烁。
3. 虽然 Minecraft 底层已使用原生支持 `.otf` 的 FreeType 引擎，但加载器硬编码校验 `FT_Get_Font_Format == "TrueType"`，导致思源黑体等原生 OpenType-CFF（`.otf`）字体无法直接加载。

## 核心特性

- **随 `guiScale` 实时同步 `oversample`**：默认按当前窗口 GUI 缩放倍率实现 1:1 物理像素对齐（可选 `AUTO_2X_SUPERSAMPLE` 2 倍超采样）；切换界面尺寸时仅刷新内存中的 FreeType 字号并重置字形缓存，无需重载整个资源包与光影。
- **矢量与像素图集严格隔离（GUI 与世界双管线）**：仅为 FreeType 矢量字体与高分辨率彩色 Emoji 位图（如 96×96 Fluent Emoji）分配独立的 `FilterMode.LINEAR` 采样图集页与 GUI 采样器；原版 Mojangles 与像素点阵字体严格留在 `FilterMode.NEAREST`，互不干扰。
- **解锁 OpenType-CFF（`.otf`）加载**：支持在标准 `"type": "ttf"` 字体声明中直接加载 `.otf` 字体文件。
- **图集安全限幅**：自动将单字光栅像素上限控制在单页 256×256 `FontTexture` 安全范围内，防止超大字号拼图失败。

## 配置文件

首次启动后自动生成于 `config/crisptype.json`：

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

- `oversampleMode`：可选 `AUTO_GUI_SCALE`（默认，1:1 对齐当前 GUI 缩放，清晰度最佳）、`AUTO_2X_SUPERSAMPLE`（2 倍超采样，告示牌与缩放文本更顺滑）或 `PACK_DEFAULT`（沿用资源包自带 `oversample`）。

## 支持环境

- **Minecraft**：26.3（后续扩展至更多版本）
- **加载器**：Fabric（>= 0.20.1，无需 Fabric API）与 NeoForge（>= 26.3）
- **运行端**：纯客户端

## 本地构建

```bash
./gradlew :neoforge:test :neoforge:build :fabric:build
```

编译产物分别输出于 `neoforge/build/libs/` 与 `fabric/build/libs/`。

## 开源许可

本项目遵循 **GNU Lesser General Public License v3.0 or later**（LGPL-3.0-or-later）开源，完整协议正文见 [LICENSE](LICENSE) 与 [COPYING.GPL](COPYING.GPL)。
