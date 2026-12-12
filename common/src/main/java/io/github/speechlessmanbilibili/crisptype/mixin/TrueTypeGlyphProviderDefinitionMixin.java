// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.mixin;

import io.github.speechlessmanbilibili.crisptype.CrispTypeRuntime;
import net.minecraft.client.gui.font.providers.TrueTypeGlyphProviderDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 放行 OpenType-CFF（.otf）矢量字体加载。
 *
 * <p>Minecraft 底层已使用 FreeType 的 {@code FT_New_Memory_Face} 加载字体，
 * 原版仅在格式校验处硬编码拒绝非 "TrueType" 格式；此处在启用配置时同步放行 "CFF"。</p>
 */
@Mixin(TrueTypeGlyphProviderDefinition.class)
public abstract class TrueTypeGlyphProviderDefinitionMixin {
    @Redirect(
            method = "load",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/lang/String;equals(Ljava/lang/Object;)Z"
            )
    )
    private boolean crisptype$allowOpenTypeCffFormat(String expected, Object actual) {
        return CrispTypeRuntime.isSupportedFontFormat(expected, actual);
    }
}
