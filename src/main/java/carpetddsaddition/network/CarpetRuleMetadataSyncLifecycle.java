/*
 * This file is part of Carpet DDS Addition, licensed under LGPL-3.0.
 */
package carpetddsaddition.network;

import carpetddsaddition.core.lifecycle.DdsLifecycleComponent;
import net.minecraft.server.MinecraftServer;

/**
 * Clears metadata caches at server lifecycle boundaries.
 * 在服务端加载、重载和关闭时清理元数据缓存。
 */
public final class CarpetRuleMetadataSyncLifecycle implements DdsLifecycleComponent {
    public static final CarpetRuleMetadataSyncLifecycle INSTANCE =
            new CarpetRuleMetadataSyncLifecycle();

    private CarpetRuleMetadataSyncLifecycle() {}

    @Override
    public void onServerLoaded(MinecraftServer server) {
        CarpetRuleMetadataSync.resetCaches();
    }

    @Override
    public void onReload(MinecraftServer server) {
        CarpetRuleMetadataSync.resetCaches();
    }

    @Override
    public void onServerClosed(MinecraftServer server) {
        CarpetRuleMetadataSync.resetCaches();
    }
}
