/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply.compat;

import carpet.patches.EntityPlayerMPFake;
import carpetddsaddition.feature.materialsupply.MaterialSupplyLootTableState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;

import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;

/**
 * Vanilla access gates for source withdrawal and operator-only read inspection.
 * Withdrawals remain restricted to ordinary source storage; read inspection may include
 * any supported block container, but both paths honor vanilla locks and pending loot tables.
 * Third-party claim protections are not inferred from vanilla canOpen checks.
 * 取材仍限普通仓储；管理员只读查询可检查其他容器，但两者均遵守原版锁箱和未生成战利品检查。
 */
public final class MaterialSupplyContainerAccess {
    private MaterialSupplyContainerAccess(){}

    public static boolean canWithdraw(ServerPlayer player,Container storage){
        return canAccess(player,storage,true);
    }

    /** Read-only inventory inspection may include non-source containers such as hoppers and furnaces. */
    public static boolean canReadInventory(ServerPlayer player,Container storage){
        return canAccess(player,storage,false);
    }

    private static boolean canAccess(ServerPlayer player,Container storage,boolean ordinaryStorageOnly){
        if(player==null||!player.isAlive()||player.isSpectator()
                ||player instanceof EntityPlayerMPFake
                ||storage==null||!(storage instanceof BaseContainerBlockEntity))
            return false;
        if(ordinaryStorageOnly
                &&!MaterialSupplyWorldScan.isOrdinaryStorage((BaseContainerBlockEntity)storage))
            return false;
        // Inventory.getItem may generate a pending loot table before the normal player-open path.
        // 未开启过的战利品箱不能在扫描时提前生成或领取战利品。
        try{
            if(storage instanceof RandomizableContainerBlockEntity
                    &&(!(storage instanceof MaterialSupplyLootTableState)
                    ||((MaterialSupplyLootTableState)storage).dds$hasPendingLootTable()))
                return false;
            return ((BaseContainerBlockEntity)storage).canOpen(player);
        }catch(RuntimeException error){
            // A malformed lock or third-party override must never turn denial into access.
            // 原版锁或第三方重写检查抛出异常时安全拒绝，禁止绕过。
            return false;
        }
    }
}
