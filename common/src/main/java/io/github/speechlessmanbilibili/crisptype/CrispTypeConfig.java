// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * CrispType 客户端配置模型。
 *
 * <p>使用纯 JSON 文件（{@code config/crisptype.json}）持久化，确保在 Fabric 与 NeoForge 上行为完全一致且零额外依赖。</p>
 */
public final class CrispTypeConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("CrispType");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** 允许的最低与最高有效超采样倍率边界，防止极端缩放导致字形尺寸溢出 256×256 图集页。 */
    public static final float MIN_OVERSAMPLE = 1.0f;
    public static final float MAX_OVERSAMPLE = 12.0f;

    /** 最小与最大超采样微调倍率。 */
    public static final float MIN_MULTIPLIER = 0.5f;
    public static final float MAX_MULTIPLIER = 4.0f;

    /**
     * 矢量字体超采样倍率决策模式。
     */
    public enum OversampleMode {
        /** 精确对齐当前窗口 GUI 缩放倍率（1:1 物理像素对齐，锐度最高）。 */
        AUTO_GUI_SCALE,
        /** 按当前窗口 GUI 缩放倍率的 2 倍超采样（配合线性滤波，缩放告示牌与悬浮文本更平滑）。 */
        AUTO_2X_SUPERSAMPLE,
        /** 保持资源包 default.json 中声明的原始 oversample。 */
        PACK_DEFAULT
    }

    public OversampleMode oversampleMode = OversampleMode.AUTO_GUI_SCALE;
    public float oversampleMultiplier = 1.0f;
    public boolean linearFilterVectorFonts = true;
    public boolean linearFilterHighResColorBitmaps = true;
    public float highResColorBitmapMinOversample = 2.0f;
    public boolean allowOpenTypeCff = true;
    public boolean autoReloadOnGuiScaleChange = true;

    /**
     * 校验并修正配置字段至安全边界。
     */
    public void sanitize() {
        if (oversampleMode == null) {
            oversampleMode = OversampleMode.AUTO_GUI_SCALE;
        }
        if (!Float.isFinite(oversampleMultiplier)) {
            oversampleMultiplier = 1.0f;
        }
        oversampleMultiplier = Math.max(MIN_MULTIPLIER, Math.min(MAX_MULTIPLIER, oversampleMultiplier));
        if (!Float.isFinite(highResColorBitmapMinOversample)) {
            highResColorBitmapMinOversample = 2.0f;
        }
        highResColorBitmapMinOversample = Math.max(1.5f, Math.min(16.0f, highResColorBitmapMinOversample));
    }

    /**
     * 从指定路径加载配置；文件不存在时写入默认配置，损坏时安全回退默认配置。
     */
    public static CrispTypeConfig load(Path path) {
        if (Files.isRegularFile(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                CrispTypeConfig parsed = GSON.fromJson(reader, CrispTypeConfig.class);
                if (parsed != null) {
                    parsed.sanitize();
                    return parsed;
                }
            } catch (Exception e) {
                LOGGER.warn("读取 CrispType 配置文件失败，已回退默认配置: {}", path, e);
            }
        }
        CrispTypeConfig defaults = new CrispTypeConfig();
        defaults.save(path);
        return defaults;
    }

    /**
     * 将当前配置写入指定路径。
     */
    public void save(Path path) {
        sanitize();
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
                writer.write('\n');
            }
        } catch (IOException e) {
            LOGGER.warn("保存 CrispType 配置文件失败: {}", path, e);
        }
    }
}
