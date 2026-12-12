// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.mixin;

import com.mojang.blaze3d.font.GlyphProvider;
import io.github.speechlessmanbilibili.crisptype.CrispTypeRuntime;
import io.github.speechlessmanbilibili.crisptype.duck.CrispTypeFontManager;
import io.github.speechlessmanbilibili.crisptype.duck.CrispTypeTrueTypeProvider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.Identifier;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.Map;

/**
 * 在资源应用完成与 GUI 缩放变更时，轻量化同步全部矢量字体提供者的超采样倍率并刷新字形缓存。
 */
@Mixin(FontManager.class)
public abstract class FontManagerMixin implements CrispTypeFontManager {
    @Shadow
    @Final
    private Map<Identifier, FontSet> fontSets;

    @Shadow
    public abstract void updateOptions(Options options);

    @Override
    public void crisptype$syncGuiScale(Minecraft minecraft) {
        if (minecraft == null || minecraft.options == null) {
            return;
        }
        boolean anyChanged = false;
        for (FontSet fontSet : this.fontSets.values()) {
            List<GlyphProvider.Conditional> providers = ((FontSetAccessor) fontSet).crisptype$getAllProviders();
            if (providers == null) {
                continue;
            }
            for (GlyphProvider.Conditional conditional : providers) {
                GlyphProvider provider = conditional.provider();
                if (provider instanceof CrispTypeTrueTypeProvider crispProvider && crispProvider.crisptype$syncWithCurrentGuiScale()) {
                    anyChanged = true;
                }
            }
        }
        if (anyChanged) {
            this.updateOptions(minecraft.options);
            CrispTypeRuntime.LOGGER.debug("已随 GUI 缩放更新矢量字体超采样倍率（guiScale={}）", CrispTypeRuntime.queryCurrentGuiScale());
        }
    }

    @Inject(method = "apply", at = @At("TAIL"))
    private void crisptype$syncAfterFontReload(@Coerce Object preparation, ProfilerFiller profiler, CallbackInfo ci) {
        if (CrispTypeRuntime.getConfig().autoReloadOnGuiScaleChange) {
            this.crisptype$syncGuiScale(Minecraft.getInstance());
        }
    }
}
