// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.mixin;

import com.mojang.blaze3d.font.GlyphBitmap;
import com.mojang.blaze3d.font.GlyphInfo;
import io.github.speechlessmanbilibili.crisptype.CrispTypeRuntime;
import io.github.speechlessmanbilibili.crisptype.duck.CrispTypeFontTexture;
import net.minecraft.client.gui.font.FontTexture;
import net.minecraft.client.gui.font.GlyphStitcher;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.List;

/**
 * 在 {@code GlyphStitcher} 新建图集页时，按触发分配的字形类型配置线性或邻近采样器。
 */
@Mixin(GlyphStitcher.class)
public abstract class GlyphStitcherMixin {
    @Redirect(
            method = "stitch",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/List;add(Ljava/lang/Object;)Z"
            )
    )
    private boolean crisptype$configureNewAtlasSampler(List<FontTexture> textures, Object element, GlyphInfo info, GlyphBitmap bitmap) {
        FontTexture fontTexture = (FontTexture) element;
        if (CrispTypeRuntime.shouldUseLinearFilter(bitmap)) {
            ((CrispTypeFontTexture) fontTexture).crisptype$setLinear(true);
        }
        return textures.add(fontTexture);
    }
}
