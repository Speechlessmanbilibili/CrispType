// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.duck;

/**
 * 扩展接口：供 CrispType 在运行时按当前窗口 GUI 缩放实时同步 FreeType 字号与偏移。
 */
public interface CrispTypeTrueTypeProvider {
    /**
     * 按当前窗口 GUI 缩放重新计算并应用超采样倍率。
     *
     * @return 若实际超采样倍率发生变化并已重置字形缓存则返回 {@code true}
     */
    boolean crisptype$syncWithCurrentGuiScale();
}
