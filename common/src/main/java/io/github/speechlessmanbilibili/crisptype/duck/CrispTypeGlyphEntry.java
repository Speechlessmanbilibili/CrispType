// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.duck;

/**
 * 扩展接口：供 CrispType 清除 {@code TrueTypeGlyphProvider$GlyphEntry} 内部缓存的未烘焙字形。
 */
public interface CrispTypeGlyphEntry {
    void crisptype$clearGlyph();
}
