/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply.compat;

import carpetddsaddition.feature.materialsupply.MaterialSupplyTransfer;
import carpetddsaddition.feature.materialsupply.MaterialSupplyShulkerWindow;
import carpetddsaddition.feature.playershulkerrestock.compat.PlayerShulkerRestockCompat;
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessItems;
import carpetddsaddition.feature.quickcontaineraccess.compat.QuickContainerAccessLease;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Server-main-thread transfer between one validated world slot and a player inventory slot.
 * NOT a network handler: the future caller must derive the target and authorize the action
 * server-side. This code never scans all saved regions or loads chunks.
 * 服务端主线程转移单个来源堆；调用方必须自行完成权威授权及目标验证。
 */
public final class MaterialSupplyInventoryTransfer {
    private static final Logger LOGGER=LogManager.getLogger("Carpet DDS Addition");
    private MaterialSupplyInventoryTransfer(){}
    public enum Status {MOVED,DENIED,SOURCE_BLOCKED,STALE_SOURCE,INVALID_TARGET,NO_MATERIAL,QCA_BUSY,MORE_SHULKERS}
    public static final class Result {
        public final Status status;
        public final int moved,shulkerSlot;
        public final boolean busy;
        private Result(Status status,int moved){this(status,moved,0,false);}
        private Result(Status status,int moved,int shulkerSlot,boolean busy){
            this.status=status;this.moved=moved;this.shulkerSlot=shulkerSlot;this.busy=busy;
        }
    }
    private static Result refused(Status status){return new Result(status,0);}

    /**
     * Check only the actual accessible player inventory, not remote containers.
     * V2 SINGLE does not need a second material if the first one is still
     * present server-side but client inventory synchronization is delayed.
     */
    public static boolean hasPlayerMaterial(ServerPlayer player,ItemStack expected){
        if(player==null||expected==null||expected.isEmpty())return false;
        Inventory inventory=PlayerShulkerRestockCompat.inventory(player);
        int end=Math.min(36,inventory.getContainerSize());
        for(int slot=0;slot<end;slot++){
            ItemStack stack=inventory.getItem(slot);
            if(!stack.isEmpty()&&QuickContainerAccessItems.sameItemAndData(stack,expected))
                return true;
        }
        ItemStack offhand=player.getOffhandItem();
        return !offhand.isEmpty()&&QuickContainerAccessItems.sameItemAndData(offhand,expected);
    }

    /**
     * Choose a destination slot on the server. Legacy clients keep the original
     * order: existing compatible stack, empty main inventory, empty hotbar.
     */
    public static int findAvailablePlayerSlot(ServerPlayer player,ItemStack expected){
        return findAvailablePlayerSlot(player,expected,false);
    }

    public static int findAvailablePlayerSlot(ServerPlayer player,ItemStack expected,
                                               boolean preferSelectedHand){
        return findAvailablePlayerSlot(player,expected,preferSelectedHand,false);
    }

    /**
     * V2 single-item requests may fill the selected hand; larger batches prefer a stable destination.
     * 单件 V2 请求可以填充当前手持槽；批量请求优先选择较稳定的目标槽。
     */
    public static int findAvailablePlayerSlot(ServerPlayer player,ItemStack expected,
                                               boolean preferSelectedHand,boolean preferStableBatchSlot){
        if(player==null||expected==null||expected.isEmpty())return -1;
        Inventory inventory=PlayerShulkerRestockCompat.inventory(player);
        int end=Math.min(36,inventory.getContainerSize());
        int selected=preferSelectedHand||preferStableBatchSlot
                ?PlayerShulkerRestockCompat.selectedSlot(inventory):-1;
        if(preferSelectedHand&&selected>=0&&selected<Math.min(9,end)){
            ItemStack held=inventory.getItem(selected);
            if(held.isEmpty() || (QuickContainerAccessItems.sameItemAndData(held,expected)
                    &&held.getCount()<expected.getMaxStackSize()))
                return selected;
        }
        if(preferStableBatchSlot){
            return MaterialSupplyInventorySlotPolicy.findStableBatchSlot(end,selected,
                    slot->inventory.getItem(slot).isEmpty(),
                    slot->{
                        ItemStack existing=inventory.getItem(slot);
                        return !existing.isEmpty()
                                &&QuickContainerAccessItems.sameItemAndData(existing,expected)
                                &&existing.getCount()<expected.getMaxStackSize();
                    });
        }
        for(int slot=0;slot<end;slot++){
            ItemStack existing=inventory.getItem(slot);
            if(!existing.isEmpty()
                    &&QuickContainerAccessItems.sameItemAndData(existing,expected)
                    &&existing.getCount()<expected.getMaxStackSize())return slot;
        }
        for(int slot=9;slot<end;slot++)if(inventory.getItem(slot).isEmpty())return slot;
        for(int slot=0;slot<Math.min(9,end);slot++)if(inventory.getItem(slot).isEmpty())return slot;
        return -1;
    }

    /**
     * This internal API must receive server-derived target slot, expected item and permission.
     * A client-supplied source slot, stack, or arbitrary permission must never reach this method.
     * 必须先由服务端取得目标槽与物品身份，并验证请求权限，不能直接相信客户端。
     */
    public static Result move(ServerPlayer player,MaterialSupplyWorldScan.Source source,
                              int targetSlot,ItemStack expected,int requested,
                              BooleanSupplier authorized){
        if(player==null)return refused(Status.DENIED);
        return move(player,levelOf(player),source,targetSlot,expected,requested,authorized);
    }

    /**
     * Read the server-selected physical source world without moving the player.
     * 从服务端确定的来源维度转移物品，不传送玩家、不加载区块。
     */
    public static Result move(ServerPlayer player,ServerLevel sourceLevel,
                              MaterialSupplyWorldScan.Source source,int targetSlot,
                              ItemStack expected,int requested,BooleanSupplier authorized){
        return move(player,sourceLevel,source,targetSlot,expected,requested,0,authorized);
    }

    /** Resume a server-owned physical host-slot cursor. */
    public static Result move(ServerPlayer player,ServerLevel sourceLevel,
                              MaterialSupplyWorldScan.Source source,int targetSlot,
                              ItemStack expected,int requested,int shulkerSlot,BooleanSupplier authorized){
        if(player==null||sourceLevel==null||shulkerSlot<0)return refused(Status.DENIED);
        ServerLevel level=sourceLevel;
        requireServerThread(level);
        if(level.getServer()!=levelOf(player).getServer())return refused(Status.DENIED);
        if(source==null||expected==null||expected.isEmpty()||authorized==null
                ||requested<=0||requested>MaterialSupplyTransfer.MAX_TRANSFER
                ||!player.isAlive()||player.connection==null||player.containerMenu==null
                ||!PlayerShulkerRestockCompat.isSurvival(player))return refused(Status.DENIED);
        if(!authorized.getAsBoolean())return refused(Status.DENIED);

        Inventory target=PlayerShulkerRestockCompat.inventory(player);
        if(targetSlot<0||targetSlot>=target.getContainerSize())return refused(Status.INVALID_TARGET);
        ItemStack existing=target.getItem(targetSlot);
        int count=existing.isEmpty()?0:existing.getCount();
        if(!existing.isEmpty()&&!QuickContainerAccessItems.sameItemAndData(existing,expected))
            return refused(Status.INVALID_TARGET);
        if(count>=expected.getMaxStackSize())return refused(Status.INVALID_TARGET);

        Container storage=source.resolve(level);
        if(storage==null)return refused(Status.STALE_SOURCE);
        if(!MaterialSupplyContainerAccess.canWithdraw(player,storage))return refused(Status.SOURCE_BLOCKED);
        // The actual slot count comes from the container; reject unbounded modded containers.
        // 槽位上限来自实际容器，拒绝超出本阶段扫描预算的大型扩展容器。
        int size=storage.getContainerSize();
        if(size<=0||size>128)return refused(Status.SOURCE_BLOCKED);
        boolean leased=false;
        for(int slot=0;slot<size;slot++){
            ItemStack candidate=storage.getItem(slot);
            if(candidate.isEmpty()||!QuickContainerAccessItems.sameItemAndData(candidate,expected))
                continue;
            if(QuickContainerAccessLease.isHeldByAnyone(candidate)){leased=true;continue;}
            MaterialSupplyTransfer.Plan plan=MaterialSupplyTransfer.plan(
                    candidate.getCount(),count,expected.getMaxStackSize(),requested);
            if(plan==null)continue;

            // Revalidate the physical block entity, original stacks and authority at commit.
            // 提交前重验实体、目标堆、QCA 租约及授权，避免使用过期扫描结果。
            if(!player.isAlive()||player.containerMenu==null||!authorized.getAsBoolean())
                return refused(Status.DENIED);
            if(!MaterialSupplyContainerAccess.canWithdraw(player,storage))
                return refused(Status.SOURCE_BLOCKED);
            if(source.resolve(level)!=storage||storage.getItem(slot)!=candidate
                    ||candidate.getCount()!=plan.sourceBefore
                    ||!QuickContainerAccessItems.sameItemAndData(candidate,expected))
                return refused(Status.STALE_SOURCE);
            if(target.getItem(targetSlot)!=existing||existing.getCount()!=plan.targetBefore
                    ||!existing.isEmpty()&&!QuickContainerAccessItems.sameItemAndData(existing,expected))
                return refused(Status.INVALID_TARGET);
            if(QuickContainerAccessLease.isHeldByAnyone(candidate))
                return refused(Status.QCA_BUSY);

            ItemStack sourceAfter=candidate.copy(),targetAfter=expected.copy();
            sourceAfter.setCount(plan.sourceAfter);
            targetAfter.setCount(plan.targetAfter);
            return commit(player,target,targetSlot,storage,slot,
                    plan.sourceAfter==0?ItemStack.EMPTY:sourceAfter,targetAfter,plan.moved);
        }
        Result nested=fromStoredShulkers(level,player,source,storage,target,targetSlot,
                expected,existing,count,requested,shulkerSlot,authorized);
        if(nested.status==Status.MORE_SHULKERS&&leased)
            return new Result(nested.status,0,nested.shulkerSlot,true);
        if(nested.status!=Status.NO_MATERIAL)return nested;
        return refused(leased?Status.QCA_BUSY:Status.NO_MATERIAL);
    }

    /**
     * Read no more than eight direct shulker items per source probe.
     * Do not read nested shulkers, unloaded chunks, Ender Chests or unrelated providers.
     * 最多检查八个箱内潜影盒，生成独立的替代堆后才提交，绝不原地修改。
     */
    private static Result fromStoredShulkers(ServerLevel level,ServerPlayer player,
                    MaterialSupplyWorldScan.Source source,Container storage,Inventory target,
                    int targetSlot,ItemStack expected,ItemStack existing,int count,int requested,
                    int shulkerSlot,BooleanSupplier authorized){
        if(storage instanceof ShulkerBoxBlockEntity||QuickContainerAccessItems.isShulker(expected))
            return refused(Status.NO_MATERIAL);
        boolean busy=false;
        MaterialSupplyShulkerWindow window=MaterialSupplyShulkerWindow.scan(storage.getContainerSize(),
                shulkerSlot,MaterialSupplyShulkerContentsCompat.MAX_BOXES_PER_SOURCE,
                slot->QuickContainerAccessItems.isShulker(storage.getItem(slot)));
        for(int slot:window.slots){
            ItemStack box=storage.getItem(slot);
            if(box.isEmpty()||!QuickContainerAccessItems.isShulker(box))continue;
            if(QuickContainerAccessLease.isHeldByAnyone(box)){busy=true;continue;}
            ItemStack before=box.copy();
            MaterialSupplyShulkerContentsCompat.Prepared prepared=
                    MaterialSupplyShulkerContentsCompat.prepare(box,expected,count,requested);
            if(prepared==null)continue;
            if(!player.isAlive()||player.containerMenu==null||!authorized.getAsBoolean())
                return refused(Status.DENIED);
            if(!MaterialSupplyContainerAccess.canWithdraw(player,storage))
                return refused(Status.SOURCE_BLOCKED);
            if(source.resolve(level)!=storage||storage.getItem(slot)!=box||box.getCount()!=1
                    ||!QuickContainerAccessItems.sameItemAndData(box,before))
                return refused(Status.STALE_SOURCE);
            if(QuickContainerAccessLease.isHeldByAnyone(box))return refused(Status.QCA_BUSY);
            if(target.getItem(targetSlot)!=existing||existing.getCount()!=count
                    ||!existing.isEmpty()&&!QuickContainerAccessItems.sameItemAndData(existing,expected))
                return refused(Status.INVALID_TARGET);
            ItemStack targetAfter=expected.copy();
            targetAfter.setCount(count+prepared.moved);
            Result result=commit(player,target,targetSlot,storage,slot,
                    prepared.replacement,targetAfter,prepared.moved);
            return result.status==Status.MOVED?new Result(result.status,result.moved,slot,false):result;
        }
        if(window.nextSlot>=0)return new Result(Status.MORE_SHULKERS,0,window.nextSlot,busy);
        return refused(busy?Status.QCA_BUSY:Status.NO_MATERIAL);
    }

    /**
     * Commit a prepared personal-storage replacement using the same checked transaction.
     * 个人库存与区域库存共用扣料、发放及回滚事务。
     */
    public static boolean commitPersonal(ServerPlayer player,Inventory target,int targetSlot,
                                         Container storage,int sourceSlot,ItemStack sourceBefore,
                                         ItemStack sourceAfter,ItemStack expected,int observedCount,int moved){
        if(player==null||!player.isAlive()||player.connection==null||player.containerMenu==null
                ||!PlayerShulkerRestockCompat.isSurvival(player)
                ||target!=PlayerShulkerRestockCompat.inventory(player)
                ||(storage!=target&&storage!=player.getEnderChestInventory())
                ||sourceSlot<0||sourceSlot>=storage.getContainerSize()
                ||targetSlot<0||targetSlot>=target.getContainerSize()
                ||(storage==target&&sourceSlot==targetSlot)
                ||moved<=0||observedCount<0||moved>expected.getMaxStackSize()-observedCount)
            return false;
        requireServerThread(levelOf(player));
        ItemStack existing=target.getItem(targetSlot);
        if(storage.getItem(sourceSlot)!=sourceBefore
                ||QuickContainerAccessLease.isHeldByAnyone(sourceBefore)
                ||(!existing.isEmpty()&&QuickContainerAccessLease.isHeldByAnyone(existing))
                ||existing.getCount()!=observedCount
                ||(!existing.isEmpty()&&!QuickContainerAccessItems.sameItemAndData(existing,expected)))
            return false;
        ItemStack targetAfter=expected.copy();
        targetAfter.setCount(observedCount+moved);
        return commit(player,target,targetSlot,storage,sourceSlot,sourceAfter,targetAfter,moved).status==Status.MOVED;
    }

    /**
     * Server-side source-first commit: never grant a player stack until the
     * physical container confirms the withdrawal. Some inventory hooks can
     * silently reject a write without throwing, so both slots need readback.
     * 若容器拒绝扣料，即使 setItem 没有抛出异常也不能给玩家发放物品。
     */
    static Result commitSlots(Container target,int targetSlot,Container storage,int sourceSlot,
                              ItemStack sourceAfter,ItemStack targetAfter,int moved){
        ItemStack sourceBefore=storage.getItem(sourceSlot).copy();
        ItemStack targetBefore=target.getItem(targetSlot).copy();
        // A player must gain exactly the amount reported, and the source must
        // change (including an updated shulker-box component).
        if(moved<=0||targetAfter.isEmpty()
                ||targetAfter.getCount()-targetBefore.getCount()!=moved
                ||sameStackState(sourceBefore,sourceAfter))
            return refused(Status.STALE_SOURCE);
        try{
            // Hooks can mutate the argument. Keep expected and rollback snapshots private.
            // 写入钩子可能原地修改入参，校验与回滚快照均不得交给容器。
            storage.setItem(sourceSlot,sourceAfter.copy());
            if(!sameStackState(storage.getItem(sourceSlot),sourceAfter))
                throw new IllegalStateException("Material source did not accept withdrawal");
            target.setItem(targetSlot,targetAfter.copy());
            if(!sameStackState(storage.getItem(sourceSlot),sourceAfter)
                    ||!sameStackState(target.getItem(targetSlot),targetAfter))
                throw new IllegalStateException("Material transfer did not persist both slots");
            storage.setChanged();
            target.setChanged();
            if(!sameStackState(storage.getItem(sourceSlot),sourceAfter)
                    ||!sameStackState(target.getItem(targetSlot),targetAfter))
                throw new IllegalStateException("Material transfer changed during commit");
        }catch(RuntimeException error){
            // A failed or silently rejected setter must not leave free items.
            // If rollback cannot be independently verified, fail loudly rather
            // than treating a partial transfer as committed.
            try{
                storage.setItem(sourceSlot,sourceBefore.copy());
                target.setItem(targetSlot,targetBefore.copy());
                if(!sameStackState(storage.getItem(sourceSlot),sourceBefore)
                        ||!sameStackState(target.getItem(targetSlot),targetBefore))
                    throw new IllegalStateException("Material transfer rollback did not persist");
                storage.setChanged();
                target.setChanged();
                if(!sameStackState(storage.getItem(sourceSlot),sourceBefore)
                        ||!sameStackState(target.getItem(targetSlot),targetBefore))
                    throw new IllegalStateException("Material transfer rollback changed during notification");
            }catch(RuntimeException rollback){
                error.addSuppressed(rollback);
                throw new IllegalStateException("Material transfer rollback failed",error);
            }
            LOGGER.warn("Material withdrawal aborted and rolled back",error);
            return refused(Status.SOURCE_BLOCKED);
        }
        return new Result(Status.MOVED,moved);
    }

    private static Result commit(ServerPlayer player,Inventory target,int targetSlot,
                    Container storage,int sourceSlot,ItemStack sourceAfter,ItemStack targetAfter,
                    int moved){
        Result result=commitSlots(target,targetSlot,storage,sourceSlot,sourceAfter,targetAfter,moved);
        if(result.status!=Status.MOVED)return result;
        // Notification failure must not turn a completed withdrawal into a retryable request.
        // 库存已经提交，界面同步异常不能让同一请求重新扣料。
        try{
            player.inventoryMenu.broadcastChanges();
            if(player.containerMenu!=player.inventoryMenu)player.containerMenu.broadcastChanges();
        }catch(RuntimeException error){
            LOGGER.warn("Material transfer committed but menu synchronization failed",error);
        }
        return result;
    }

    private static boolean sameStackState(ItemStack actual,ItemStack expected){
        if(actual==null||expected==null)return false;
        if(expected.isEmpty())return actual.isEmpty();
        return !actual.isEmpty()&&actual.getCount()==expected.getCount()
                &&QuickContainerAccessItems.sameItemAndData(actual,expected);
    }

    public static ServerLevel levelOf(ServerPlayer player){
        if(player==null)throw new IllegalArgumentException("Missing player");
        //#if MC >= 12106
        //$$ return player.level();
        //#elseif MC >= 11905
        //$$ return (ServerLevel)player.level();
        //#else
        return player.getLevel();
        //#endif
    }
    private static void requireServerThread(ServerLevel level){
        if(level==null||level.getServer()==null||!level.getServer().isSameThread())
            throw new IllegalStateException("Material transfer requires the server main thread");
    }
}
