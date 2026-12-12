// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.mixin;

import com.mojang.blaze3d.font.TrueTypeGlyphProvider;
import io.github.speechlessmanbilibili.crisptype.CrispTypeRuntime;
import io.github.speechlessmanbilibili.crisptype.duck.CrispTypeGlyphEntry;
import io.github.speechlessmanbilibili.crisptype.duck.CrispTypeTrueTypeProvider;
import net.minecraft.client.gui.font.CodepointMap;
import net.minecraft.client.gui.font.providers.FreeTypeUtil;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.freetype.FT_Face;
import org.lwjgl.util.freetype.FT_Vector;
import org.lwjgl.util.freetype.FreeType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.ByteBuffer;

/**
 * 为 {@code TrueTypeGlyphProvider} 注入动态 GUI 缩放同步能力。
 *
 * <p>保留资源包原始字号、超采样倍率与偏移量；在初始化完成及窗口 GUI 缩放变化时，
 * 仅在 FreeType 互斥锁下更新像素尺寸与平移向量并清空惰性缓存，无需重载整个资源包。</p>
 */
@Mixin(TrueTypeGlyphProvider.class)
public abstract class TrueTypeGlyphProviderMixin implements CrispTypeTrueTypeProvider {
    @Shadow
    private ByteBuffer fontMemory;

    @Shadow
    private FT_Face face;

    @Shadow
    @Final
    @Mutable
    private float oversample;

    @Shadow
    @Final
    private CodepointMap<?> glyphs;

    @Unique
    private float crisptype$baseSize;

    @Unique
    private float crisptype$packOversample;

    @Unique
    private float crisptype$shiftX;

    @Unique
    private float crisptype$shiftY;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void crisptype$captureInitialParams(
            ByteBuffer fontMemory,
            FT_Face face,
            float size,
            float oversample,
            float shiftX,
            float shiftY,
            String skip,
            CallbackInfo ci
    ) {
        this.crisptype$baseSize = size;
        this.crisptype$packOversample = oversample;
        this.crisptype$shiftX = shiftX;
        this.crisptype$shiftY = shiftY;

        float target = CrispTypeRuntime.resolveEffectiveOversample(size, oversample);
        if (Math.abs(target - this.oversample) > 0.001f) {
            this.crisptype$applyOversample(target);
        }
    }

    @Override
    public boolean crisptype$syncWithCurrentGuiScale() {
        if (this.face == null) {
            return false;
        }
        float target = CrispTypeRuntime.resolveEffectiveOversample(this.crisptype$baseSize, this.crisptype$packOversample);
        if (Math.abs(target - this.oversample) <= 0.001f) {
            return false;
        }
        this.crisptype$applyOversample(target);
        return true;
    }

    @Unique
    private void crisptype$applyOversample(float newOversample) {
        synchronized (FreeTypeUtil.LIBRARY_LOCK) {
            FT_Face activeFace = this.face;
            if (activeFace == null || this.fontMemory == null) {
                return;
            }
            synchronized (activeFace) {
                if (this.face == null || this.fontMemory == null) {
                    return;
                }
                int pixelSize = Math.max(1, Math.min(CrispTypeRuntime.MAX_ATLAS_GLYPH_PIXELS, Math.round(this.crisptype$baseSize * newOversample)));
                FreeType.FT_Set_Pixel_Sizes(activeFace, pixelSize, pixelSize);
                try (MemoryStack stack = MemoryStack.stackPush()) {
                    FT_Vector shiftVec = FreeTypeUtil.setVector(
                            FT_Vector.malloc(stack),
                            this.crisptype$shiftX * newOversample,
                            -this.crisptype$shiftY * newOversample
                    );
                    FreeType.FT_Set_Transform(activeFace, null, shiftVec);
                }
                this.oversample = newOversample;
                this.glyphs.forEach((codepoint, entry) -> {
                    if (entry instanceof CrispTypeGlyphEntry crispEntry) {
                        crispEntry.crisptype$clearGlyph();
                    }
                });
            }
        }
    }
}
