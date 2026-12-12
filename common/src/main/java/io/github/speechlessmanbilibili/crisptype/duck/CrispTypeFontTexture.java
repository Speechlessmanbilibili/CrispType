// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.duck;

/**
 * 扩展接口：供 CrispType 在 {@code FontTexture} 实例上区分线性滤波图集页与邻近采样图集页。
 */
public interface CrispTypeFontTexture {
    boolean crisptype$isLinear();

    void crisptype$setLinear(boolean linear);
}
