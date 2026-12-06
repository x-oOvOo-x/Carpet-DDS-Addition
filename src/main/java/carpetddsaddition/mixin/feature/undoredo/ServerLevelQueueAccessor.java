/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.undoredo;

//#if MC >= 12109
//$$
//$$ import carpetddsaddition.feature.undoredo.compat.UndoBlockEventQueueAccess;
//$$ import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.world.level.BlockEventData;
//$$ import org.spongepowered.asm.mixin.Final;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Shadow;
//$$ import org.spongepowered.asm.mixin.Unique;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//$$ import java.util.List;
//$$
//$$ @Mixin(ServerLevel.class)
//$$ public abstract class ServerLevelQueueAccessor implements UndoBlockEventQueueAccess {
//$$     @Shadow @Final private ObjectLinkedOpenHashSet<BlockEventData> blockEvents;
//$$     @Shadow @Final private List<BlockEventData> blockEventsToReschedule;
//$$     @Unique private boolean dds$undoRunningBlockEvents;
//$$     @Unique private boolean dds$undoLevelTicking;
//$$
//$$     @Inject(method = "tick(Ljava/util/function/BooleanSupplier;)V", at = @At("HEAD"))
//$$     private void dds$beginWorldTick(CallbackInfo ci) { dds$undoLevelTicking = true; }
//$$
//$$     @Inject(method = "tick(Ljava/util/function/BooleanSupplier;)V", at = @At("RETURN"))
//$$     private void dds$endWorldTick(CallbackInfo ci) { dds$undoLevelTicking = false; }
//$$
//$$     @Inject(method = "runBlockEvents()V", at = @At("HEAD"))
//$$     private void dds$beginBlockEventDispatch(CallbackInfo ci) { dds$undoRunningBlockEvents = true; }
//$$
//$$     @Inject(method = "runBlockEvents()V", at = @At("RETURN"))
//$$     private void dds$endBlockEventDispatch(CallbackInfo ci) { dds$undoRunningBlockEvents = false; }
//$$
//$$     @Override public ObjectLinkedOpenHashSet<BlockEventData> dds$undoBlockEvents() { return blockEvents; }
//$$     @Override public List<BlockEventData> dds$undoRescheduledBlockEvents() { return blockEventsToReschedule; }
//$$     @Override public boolean dds$undoBlockEventsIdle() { return !dds$undoRunningBlockEvents && !dds$undoLevelTicking; }
//$$ }
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.UndoRedoServerLevelQueueAccessorTarget")
public abstract class ServerLevelQueueAccessor {}
//#endif
