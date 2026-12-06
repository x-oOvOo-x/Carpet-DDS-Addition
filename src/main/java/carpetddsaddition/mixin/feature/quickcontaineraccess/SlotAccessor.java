/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026  DDS and contributors
 */
package carpetddsaddition.mixin.feature.quickcontaineraccess;

import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Exposes the legacy container slot index used by QCA.
 * 提供 QCA 所需的旧版容器槽位索引。
 */
@Mixin(Slot.class)
public interface SlotAccessor {
    //#if MC < 11701
    @Accessor("slot") int carpetDdsAddition$getContainerSlot();
    //#endif
}
