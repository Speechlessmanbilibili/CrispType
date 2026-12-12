// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.mixin;

import com.mojang.blaze3d.systems.SamplerCache;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import io.github.speechlessmanbilibili.crisptype.CrispTypeRuntime;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.renderer.state.gui.GlyphRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 修正 GUI 文字渲染管线的采样器选择。
 *
 * <p>Minecraft 26.3 的 {@code GlyphRenderState#textureSetup()} 硬编码为全部 GUI 字形绑定
 * {@code FilterMode.NEAREST}，忽略了 {@code FontTexture} 自身持有的采样器；此处仅对登记为线性滤波的
 * 矢量字体与高分彩色 Emoji 图集视图切换为 {@code FilterMode.LINEAR}，其余像素字体保持原样。</p>
 */
@Mixin(GlyphRenderState.class)
public abstract class GlyphRenderStateMixin {
    @Shadow
    @Final
    private TextRenderable renderable;

    @Redirect(
            method = "textureSetup",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/SamplerCache;getClampToEdge(Lcom/mojang/renderpearl/api/textures/FilterMode;)Lcom/mojang/renderpearl/api/textures/GpuSampler;"
            )
    )
    private GpuSampler crisptype$selectGuiGlyphSampler(SamplerCache cache, FilterMode originalMode) {
        FilterMode mode = CrispTypeRuntime.isLinearTextureView(this.renderable.textureView())
                ? FilterMode.LINEAR
                : originalMode;
        return cache.getClampToEdge(mode);
    }
}
