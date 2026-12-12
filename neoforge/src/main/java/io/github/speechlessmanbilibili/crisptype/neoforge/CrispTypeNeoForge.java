// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.neoforge;

import io.github.speechlessmanbilibili.crisptype.CrispTypeRuntime;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

/**
 * CrispType NeoForge 客户端入口。
 */
@Mod(value = CrispTypeRuntime.MOD_ID, dist = Dist.CLIENT)
public final class CrispTypeNeoForge {
    public CrispTypeNeoForge() {
        CrispTypeRuntime.init(FMLPaths.CONFIGDIR.get());
    }
}
