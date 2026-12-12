// SPDX-FileCopyrightText: 2026 Speechlessmanbilibili
// SPDX-License-Identifier: LGPL-3.0-or-later

package io.github.speechlessmanbilibili.crisptype.fabric;

import io.github.speechlessmanbilibili.crisptype.CrispTypeRuntime;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/**
 * CrispType Fabric 客户端入口。
 */
public final class CrispTypeFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CrispTypeRuntime.init(FabricLoader.getInstance().getConfigDir());
    }
}
