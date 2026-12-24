/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply;

import carpetddsaddition.core.lifecycle.DdsLifecycleComponent;
import net.minecraft.server.MinecraftServer;

/**
 * Discard connection-scoped region claims on world/server replacement.
 * 在服务器开启或关闭时清除连接态区域，禁止跨世界复用旧会话。
 */
public final class MaterialSupplyProfileLifecycle implements DdsLifecycleComponent {
    public static final MaterialSupplyProfileLifecycle INSTANCE=new MaterialSupplyProfileLifecycle();
    private MaterialSupplyProfileLifecycle(){}
    @Override public void onServerLoaded(MinecraftServer server){MaterialSupplyProfileNetwork.reset();}
    @Override public void onServerClosed(MinecraftServer server){MaterialSupplyProfileNetwork.reset();}
}
