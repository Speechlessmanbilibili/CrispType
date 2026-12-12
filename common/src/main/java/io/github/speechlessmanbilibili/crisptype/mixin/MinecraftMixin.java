// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.mixin;

import io.github.speechlessmanbilibili.crisptype.CrispTypeRuntime;
import io.github.speechlessmanbilibili.crisptype.duck.CrispTypeFontManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.font.FontManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 监听客户端 GUI 尺寸与缩放倍率变化，触发轻量矢量字体同步。
 */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    @Final
    private FontManager fontManager;

    @Inject(method = "resizeGui", at = @At("TAIL"))
    private void crisptype$onResizeGui(CallbackInfo ci) {
        if (CrispTypeRuntime.getConfig().autoReloadOnGuiScaleChange && this.fontManager != null) {
            ((CrispTypeFontManager) this.fontManager).crisptype$syncGuiScale((Minecraft) (Object) this);
        }
    }
}
