// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.mixin;

import io.github.speechlessmanbilibili.crisptype.duck.CrispTypeVectorGlyphBitmap;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 为 FreeType 矢量字形位图打上类型标记，使图集分配器能以 O(1) 开销区分矢量字形与像素点阵字形。
 */
@Mixin(targets = "com.mojang.blaze3d.font.TrueTypeGlyphProvider$Glyph$1")
public abstract class TrueTypeGlyphBitmapMixin implements CrispTypeVectorGlyphBitmap {
}
