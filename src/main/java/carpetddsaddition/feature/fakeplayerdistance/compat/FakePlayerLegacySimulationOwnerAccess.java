package carpetddsaddition.feature.fakeplayerdistance.compat;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import net.minecraft.server.level.ServerPlayer;

/** Read-only 1.21.4 simulation graph source state from the native DistanceManager. */
public interface FakePlayerLegacySimulationOwnerAccess {
    Long2ObjectMap<ObjectSet<ServerPlayer>> dds$playersPerChunk();
    int dds$serverSimulationDistance();
}
