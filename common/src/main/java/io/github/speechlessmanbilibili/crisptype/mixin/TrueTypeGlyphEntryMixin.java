// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.mixin;

import com.mojang.blaze3d.font.UnbakedGlyph;
import io.github.speechlessmanbilibili.crisptype.duck.CrispTypeGlyphEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * 为 {@code TrueTypeGlyphProvider$GlyphEntry} 暴露清空字形缓存能力，以支持无感缩放重载。
 */
@Mixin(targets = "com.mojang.blaze3d.font.TrueTypeGlyphProvider$GlyphEntry")
public abstract class TrueTypeGlyphEntryMixin implements CrispTypeGlyphEntry {
    @Shadow
    private volatile UnbakedGlyph glyph;

    @Override
    public void crisptype$clearGlyph() {
        this.glyph = null;
    }
}
