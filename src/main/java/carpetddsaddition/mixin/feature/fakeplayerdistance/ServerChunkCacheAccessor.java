/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12104
//$$ import net.minecraft.server.level.ServerChunkCache;
//$$ import net.minecraft.server.level.ChunkMap;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.gen.Accessor;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 12104
//$$ @Mixin(ServerChunkCache.class)
//$$ public interface ServerChunkCacheAccessor {
//$$     @Accessor("chunkMap") ChunkMap dds$getChunkMap();
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerDistanceServerChunkCache")
public interface ServerChunkCacheAccessor {}
//#endif
