// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.duck;

import net.minecraft.client.Minecraft;

/**
 * 扩展接口：供窗口缩放事件触发 {@code FontManager} 轻量化字形图集重载。
 */
public interface CrispTypeFontManager {
    void crisptype$syncGuiScale(Minecraft minecraft);
}
