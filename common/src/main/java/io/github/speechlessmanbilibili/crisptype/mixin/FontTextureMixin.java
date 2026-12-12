// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.mixin;

import com.mojang.blaze3d.font.GlyphBitmap;
import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.textures.FilterMode;
import io.github.speechlessmanbilibili.crisptype.CrispTypeRuntime;
import io.github.speechlessmanbilibili.crisptype.duck.CrispTypeFontTexture;
import net.minecraft.client.gui.font.FontTexture;
import net.minecraft.client.gui.font.glyphs.BakedSheetGlyph;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 为 {@code FontTexture} 增加线性滤波隔离标记。
 *
 * <p>确保矢量字形（及可选高分彩色 Emoji）与原版像素点阵字形严格分配至不同图集页，
 * 互不干扰采样模式。</p>
 */
@Mixin(FontTexture.class)
public abstract class FontTextureMixin implements CrispTypeFontTexture {
    @Unique
    private boolean crisptype$linear;

    @Override
    public boolean crisptype$isLinear() {
        return this.crisptype$linear;
    }

    @Override
    public void crisptype$setLinear(boolean linear) {
        this.crisptype$linear = linear;
        AbstractTextureAccessor accessor = (AbstractTextureAccessor) this;
        accessor.crisptype$setSampler(
                RenderSystem.getSamplerCache().getClampToEdge(linear ? FilterMode.LINEAR : FilterMode.NEAREST)
        );
        CrispTypeRuntime.setLinearTextureView(accessor.crisptype$getTextureView(), linear);
    }

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void crisptype$enforceFilterIsolation(GlyphInfo info, GlyphBitmap bitmap, CallbackInfoReturnable<BakedSheetGlyph> cir) {
        if (CrispTypeRuntime.shouldUseLinearFilter(bitmap) != this.crisptype$linear) {
            cir.setReturnValue(null);
        }
    }
}
