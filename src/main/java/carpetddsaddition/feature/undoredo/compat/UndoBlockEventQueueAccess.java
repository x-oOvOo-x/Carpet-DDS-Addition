/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.undoredo.compat;

//#if MC >= 12109
//$$ import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
//$$ import net.minecraft.world.level.BlockEventData;
//$$ import java.util.List;
//#endif

public interface UndoBlockEventQueueAccess {
    //#if MC >= 12109
    //$$ ObjectLinkedOpenHashSet<BlockEventData> dds$undoBlockEvents();
    //$$ List<BlockEventData> dds$undoRescheduledBlockEvents();
    //$$ boolean dds$undoBlockEventsIdle();
    //#endif
}
