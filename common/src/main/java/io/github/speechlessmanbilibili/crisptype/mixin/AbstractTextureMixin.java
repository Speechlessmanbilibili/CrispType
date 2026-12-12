// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.mixin;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import io.github.speechlessmanbilibili.crisptype.CrispTypeRuntime;
import net.minecraft.client.renderer.texture.AbstractTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在纹理资源释放前注销其线性滤波视图登记，防止图集重置或重载时残留失效引用。
 */
@Mixin(AbstractTexture.class)
public abstract class AbstractTextureMixin {
    @Shadow
    protected GpuTextureView textureView;

    @Inject(method = "releaseTextures", at = @At("HEAD"))
    private void crisptype$unregisterLinearViewOnRelease(CallbackInfo ci) {
        if (this.textureView != null) {
            CrispTypeRuntime.unregisterLinearTextureView(this.textureView);
        }
    }
}
