/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.materialsupply;

import carpetddsaddition.feature.materialsupply.MaterialSupplyLootTableState;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
//#if MC >= 12005
//$$ import net.minecraft.resources.ResourceKey;
//$$ import net.minecraft.world.level.storage.loot.LootTable;
//#else
import net.minecraft.resources.ResourceLocation;
//#endif

/**
 * Reads the existing loot table reference without generating chest contents.
 * Different MC versions use ResourceLocation or ResourceKey for the same field.
 * 仅查询尚未生成的战利品表引用，不调用读取槽位或生成战利品的方法。
 */
@Mixin(RandomizableContainerBlockEntity.class)
public abstract class RandomizableContainerBlockEntityMixin implements MaterialSupplyLootTableState {
    //#if MC >= 12005
    //$$ @Shadow protected ResourceKey<LootTable> lootTable;
    //#else
    @Shadow protected ResourceLocation lootTable;
    //#endif

    @Override public boolean dds$hasPendingLootTable(){
        return lootTable!=null;
    }
}
