/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$ import it.unimi.dsi.fastutil.longs.Long2LongMap;
//$$ import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
//$$ import net.minecraft.world.ticks.LevelChunkTicks;
//#endif

/** Native level scheduling indexes; chunk storage must be changed through public APIs.
 *  原生世界调度索引；区块任务必须通过公共 API 修改。 */
public interface UndoQueueAccess<T> {
    //#if MC >= 12109
    //$$ Long2ObjectMap<LevelChunkTicks<T>> dds$undoContainers();
    //$$ Long2LongMap dds$undoNextTicks();
    //$$ boolean dds$undoQueueIdle();
    //#endif
}
