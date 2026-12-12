// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CrispType 核心算法与配置持久化单元测试。
 */
final class CrispTypeRuntimeTest {

    @Test
    void autoGuiScaleSyncsOversampleAndClampsToAtlasSafetyLimit() {
        CrispTypeConfig cfg = new CrispTypeConfig();
        // 常规字号 11、GUI 缩放 4x -> 精确 4.0，1:1 物理像素对齐
        assertEquals(4.0f, CrispTypeRuntime.resolveEffectiveOversample(cfg, 11.0f, 2.0f, 4), 1e-4f);
        // 早期启动阶段窗口未就绪（guiScale = 0）时回退至资源包默认值
        assertEquals(2.5f, CrispTypeRuntime.resolveEffectiveOversample(cfg, 11.0f, 2.5f, 0), 1e-4f);
        // 超大字号（80 px）在 6x GUI 缩放下不得溢出 250 px 单字图集安全上限
        assertEquals(250.0f / 80.0f, CrispTypeRuntime.resolveEffectiveOversample(cfg, 80.0f, 4.0f, 6), 1e-4f);
    }

    @Test
    void supersampleAndPackDefaultModesBehaveAsConfigured() {
        CrispTypeConfig cfg = new CrispTypeConfig();
        cfg.oversampleMode = CrispTypeConfig.OversampleMode.AUTO_2X_SUPERSAMPLE;
        assertEquals(8.0f, CrispTypeRuntime.resolveEffectiveOversample(cfg, 11.0f, 2.0f, 4), 1e-4f);

        cfg.oversampleMode = CrispTypeConfig.OversampleMode.PACK_DEFAULT;
        assertEquals(3.0f, CrispTypeRuntime.resolveEffectiveOversample(cfg, 11.0f, 3.0f, 6), 1e-4f);
    }

    @Test
    void linearFilterAppliesOnlyToVectorFontsAndHighResColorBitmaps() {
        CrispTypeConfig cfg = new CrispTypeConfig();
        // FreeType 矢量字体 -> 启用线性滤波
        assertTrue(CrispTypeRuntime.shouldUseLinearFilter(cfg, true, false, 4.0f));
        // 原版像素位图字体（非矢量、非彩色）-> 严格保持 NEAREST
        assertFalse(CrispTypeRuntime.shouldUseLinearFilter(cfg, false, false, 1.0f));
        assertFalse(CrispTypeRuntime.shouldUseLinearFilter(cfg, false, false, 4.0f));
        // 高分辨率彩色 Emoji 位图（例如 96×96 / 12 = 8.0x）-> 启用线性滤波
        assertTrue(CrispTypeRuntime.shouldUseLinearFilter(cfg, false, true, 8.0f));
        // 1x 像素彩色图标 -> 严格保持 NEAREST
        assertFalse(CrispTypeRuntime.shouldUseLinearFilter(cfg, false, true, 1.0f));

        cfg.linearFilterHighResColorBitmaps = false;
        assertFalse(CrispTypeRuntime.shouldUseLinearFilter(cfg, false, true, 8.0f));
    }

    @Test
    void openTypeCffFormatAllowedOnlyWhenEnabled() {
        CrispTypeConfig cfg = new CrispTypeConfig();
        assertTrue(CrispTypeRuntime.isSupportedFontFormat(cfg, "TrueType", "TrueType"));
        assertTrue(CrispTypeRuntime.isSupportedFontFormat(cfg, "TrueType", "CFF"));
        assertFalse(CrispTypeRuntime.isSupportedFontFormat(cfg, "TrueType", "Type 1"));

        cfg.allowOpenTypeCff = false;
        assertFalse(CrispTypeRuntime.isSupportedFontFormat(cfg, "TrueType", "CFF"));
        assertTrue(CrispTypeRuntime.isSupportedFontFormat(cfg, "TrueType", "TrueType"));
    }

    @Test
    void configRoundTripAndCorruptionFallback(@TempDir Path tempDir) throws Exception {
        Path file = tempDir.resolve("crisptype.json");
        CrispTypeConfig created = CrispTypeConfig.load(file);
        assertTrue(Files.isRegularFile(file));
        assertEquals(CrispTypeConfig.OversampleMode.AUTO_GUI_SCALE, created.oversampleMode);

        created.oversampleMode = CrispTypeConfig.OversampleMode.AUTO_2X_SUPERSAMPLE;
        created.oversampleMultiplier = 99.0f; // 应被安全裁剪至上限 4.0
        created.save(file);

        CrispTypeConfig reloaded = CrispTypeConfig.load(file);
        assertEquals(CrispTypeConfig.OversampleMode.AUTO_2X_SUPERSAMPLE, reloaded.oversampleMode);
        assertEquals(CrispTypeConfig.MAX_MULTIPLIER, reloaded.oversampleMultiplier, 1e-4f);

        // 损坏 JSON 应优雅回退默认值而不抛异常
        Files.writeString(file, "{ invalid json", StandardCharsets.UTF_8);
        CrispTypeConfig fallback = CrispTypeConfig.load(file);
        assertEquals(CrispTypeConfig.OversampleMode.AUTO_GUI_SCALE, fallback.oversampleMode);
        assertTrue(fallback.allowOpenTypeCff);
    }

    @Test
    void linearTextureViewRegistryTracksAndUnregistersCleanly() {
        Object linearView = new Object();
        Object nearestView = new Object();

        assertFalse(CrispTypeRuntime.isLinearTextureView(null));
        assertFalse(CrispTypeRuntime.isLinearTextureView(linearView));

        CrispTypeRuntime.setLinearTextureView(linearView, true);
        CrispTypeRuntime.setLinearTextureView(nearestView, false);
        assertTrue(CrispTypeRuntime.isLinearTextureView(linearView));
        assertFalse(CrispTypeRuntime.isLinearTextureView(nearestView));

        CrispTypeRuntime.unregisterLinearTextureView(linearView);
        assertFalse(CrispTypeRuntime.isLinearTextureView(linearView));
    }
}
