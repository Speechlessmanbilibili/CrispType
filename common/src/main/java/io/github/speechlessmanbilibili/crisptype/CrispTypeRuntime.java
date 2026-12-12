// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype;

import com.mojang.blaze3d.font.GlyphBitmap;
import io.github.speechlessmanbilibili.crisptype.duck.CrispTypeVectorGlyphBitmap;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * CrispType 运行时核心决策器。
 *
 * <p>集中处理超采样倍率计算、平滑滤波判定、线性图集视图登记与字体格式兼容性校验，供各 Mixin 与单元测试复用。</p>
 */
public final class CrispTypeRuntime {
    public static final String MOD_ID = "crisptype";
    public static final Logger LOGGER = LoggerFactory.getLogger("CrispType");

    /** Minecraft 单张 FontTexture 图集尺寸为 256×256 且强制保留 1 px 间距，单字像素上限取 250 以预留字形边界余量。 */
    public static final int MAX_ATLAS_GLYPH_PIXELS = 250;

    /** 登记当前处于活跃状态的线性滤波字形图集视图，供 GUI 渲染管线（GlyphRenderState）以 O(1) 判定采样模式。 */
    private static final Set<Object> LINEAR_TEXTURE_VIEWS = ConcurrentHashMap.newKeySet();

    private static volatile CrispTypeConfig config = new CrispTypeConfig();
    private static volatile Path configPath;

    private CrispTypeRuntime() {
    }

    /**
     * 在客户端初始化阶段载入配置文件。
     */
    public static void init(Path configDir) {
        Path path = configDir.resolve("crisptype.json");
        configPath = path;
        config = CrispTypeConfig.load(path);
        LOGGER.info("CrispType 已就绪：mode={}，linearVector={}，linearColorEmoji={}，allowOTF={}",
                config.oversampleMode,
                config.linearFilterVectorFonts,
                config.linearFilterHighResColorBitmaps,
                config.allowOpenTypeCff);
    }

    public static CrispTypeConfig getConfig() {
        return config;
    }

    public static void setConfigForTest(CrispTypeConfig newConfig) {
        newConfig.sanitize();
        config = newConfig;
    }

    public static Path getConfigPath() {
        return configPath;
    }

    /**
     * 安全读取当前窗口 GUI 缩放倍率；若窗口尚未完成初始化，返回 0 表示暂不可用。
     */
    public static int queryCurrentGuiScale() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getWindow() != null) {
                int scale = mc.getWindow().getGuiScale();
                if (scale > 0) {
                    return scale;
                }
            }
        } catch (Throwable ignored) {
            // 早期启动阶段或无头单元测试环境下无 Minecraft 实例，安全回退
        }
        return 0;
    }

    /**
     * 按当前配置与运行窗口 GUI 缩放计算有效 oversample。
     */
    public static float resolveEffectiveOversample(float baseSize, float packOversample) {
        return resolveEffectiveOversample(config, baseSize, packOversample, queryCurrentGuiScale());
    }

    /**
     * 纯函数版本的有效 oversample 计算逻辑，便于单元测试与跨平台复用。
     *
     * @param cfg            当前生效配置
     * @param baseSize       资源包中声明的字体逻辑字号
     * @param packOversample 资源包中声明的原始 oversample
     * @param guiScale       当前窗口 GUI 缩放倍率（小于等于 0 表示窗口尚未就绪）
     * @return 安全限幅后的有效 oversample
     */
    public static float resolveEffectiveOversample(CrispTypeConfig cfg, float baseSize, float packOversample, int guiScale) {
        float safePack = (Float.isFinite(packOversample) && packOversample > 0.0f) ? packOversample : 1.0f;
        float raw;
        if (cfg.oversampleMode == CrispTypeConfig.OversampleMode.PACK_DEFAULT || guiScale <= 0) {
            raw = safePack;
        } else if (cfg.oversampleMode == CrispTypeConfig.OversampleMode.AUTO_2X_SUPERSAMPLE) {
            raw = guiScale * 2.0f * cfg.oversampleMultiplier;
        } else {
            raw = guiScale * cfg.oversampleMultiplier;
        }
        float clamped = Math.max(CrispTypeConfig.MIN_OVERSAMPLE, Math.min(CrispTypeConfig.MAX_OVERSAMPLE, raw));
        // 若按当前字号计算出的光栅像素会超出单页 256×256 FontTexture 安全上限，自动按比例下限幅避免拼图失败
        if (Float.isFinite(baseSize) && baseSize > 0.0f) {
            float maxForAtlas = MAX_ATLAS_GLYPH_PIXELS / baseSize;
            if (clamped > maxForAtlas) {
                clamped = Math.max(CrispTypeConfig.MIN_OVERSAMPLE, maxForAtlas);
            }
        }
        return clamped;
    }

    /**
     * 判定某个字形位图是否应当分配至线性滤波（FilterMode.LINEAR）图集页。
     *
     * <p>像素点阵字体（如原版 Mojangles 与低分辨率像素图标）始终保持 NEAREST，避免像素艺术发糊。</p>
     */
    public static boolean shouldUseLinearFilter(GlyphBitmap bitmap) {
        if (bitmap == null) {
            return false;
        }
        boolean isVector = bitmap instanceof CrispTypeVectorGlyphBitmap;
        return shouldUseLinearFilter(config, isVector, bitmap.isColored(), bitmap.getOversample());
    }

    /**
     * 纯函数版本的线性滤波判定逻辑。
     */
    public static boolean shouldUseLinearFilter(CrispTypeConfig cfg, boolean isVector, boolean isColored, float oversample) {
        if (isVector) {
            return cfg.linearFilterVectorFonts;
        }
        if (isColored && cfg.linearFilterHighResColorBitmaps) {
            return Float.isFinite(oversample) && oversample >= cfg.highResColorBitmapMinOversample;
        }
        return false;
    }

    /**
     * 判断 FreeType 返回的字体格式名称是否允许加载。
     *
     * <p>原版仅放行 "TrueType"；启用 {@code allowOpenTypeCff} 后同步放行 OpenType-CFF（.otf）。</p>
     */
    public static boolean isSupportedFontFormat(String expected, Object actual) {
        return isSupportedFontFormat(config, expected, actual);
    }

    public static boolean isSupportedFontFormat(CrispTypeConfig cfg, String expected, Object actual) {
        if (expected != null && expected.equals(actual)) {
            return true;
        }
        return cfg.allowOpenTypeCff && "TrueType".equals(expected) && "CFF".equals(actual);
    }

    /**
     * 登记或移除线性滤波字形图集的 GPU 纹理视图。
     */
    public static void setLinearTextureView(Object textureView, boolean linear) {
        if (textureView == null) {
            return;
        }
        if (linear) {
            LINEAR_TEXTURE_VIEWS.add(textureView);
        } else {
            LINEAR_TEXTURE_VIEWS.remove(textureView);
        }
    }

    /**
     * 在纹理释放时注销其 GPU 纹理视图，避免图集重置或资源包重载后残留旧引用。
     */
    public static void unregisterLinearTextureView(Object textureView) {
        if (textureView != null) {
            LINEAR_TEXTURE_VIEWS.remove(textureView);
        }
    }

    /**
     * 判定指定 GPU 纹理视图是否属于启用线性滤波的矢量或高分彩色字形图集。
     */
    public static boolean isLinearTextureView(Object textureView) {
        return textureView != null && LINEAR_TEXTURE_VIEWS.contains(textureView);
    }
}
