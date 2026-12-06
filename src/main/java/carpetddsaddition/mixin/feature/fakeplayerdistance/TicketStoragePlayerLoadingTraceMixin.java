/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12105 && MC <= 260300
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerTicketMutationAccess;
//$$ import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerTicketMutationJournal;
//$$ import net.minecraft.server.level.Ticket;
//$$ import net.minecraft.server.level.TicketType;
//$$ import net.minecraft.world.level.TicketStorage;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.Unique;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

/**
 * Watches probed targets for later Vanilla PLAYER_LOADING ticket operations.
 * Never modifies native ticket state, return values or the dispatcher.
 */
//#if MC >= 12105 && MC <= 260300
//$$ @Mixin(TicketStorage.class)
//$$ public abstract class TicketStoragePlayerLoadingTraceMixin implements FakePlayerTicketMutationAccess {
//$$     @Unique private long dds$mutationSequence;
//$$     @Unique private final FakePlayerTicketMutationJournal dds$watch = new FakePlayerTicketMutationJournal();
//$$ //
//$$     @Override
//$$     public String dds$lastPlayerTicketMutation(long chunk) {
//$$         return dds$watch.last(chunk);
//$$     }
//$$ //
//$$     @Override
//$$     public String dds$playerTicketMutationHistory(long chunk) {
//$$         return dds$watch.history(chunk);
//$$     }
//$$ //
//$$     @Unique
//$$     private void dds$recordTicketMutation(long chunk, Ticket ticket, boolean added, boolean changed) {
//$$         if (ticket.getType() != TicketType.PLAYER_LOADING) return;
//$$         long sequence = ++dds$mutationSequence;
//$$         // Most servers never arm a diagnostic watch. Avoid allocating a
//$$         // String for every Vanilla ticket mutation on that hot path.
//$$         if (!dds$watch.isWatched(chunk)) return;
//$$         String action = added ? (changed ? "ADD" : "ADD_DUPLICATE")
//$$                 : (changed ? "REMOVE" : "REMOVE_MISSING");
//$$         dds$watch.record(chunk, action + " #" + sequence);
//$$     }
//$$ //
//$$     @Inject(method = "addTicket(JLnet/minecraft/server/level/Ticket;)Z", at = @At("RETURN"))
//$$     private void dds$observedPlayerTicketAdd(long chunk, Ticket ticket,
//$$                                               CallbackInfoReturnable<Boolean> cir) {
//$$         dds$recordTicketMutation(chunk, ticket, true, cir.getReturnValue());
//$$     }
//$$ //
//$$     @Inject(method = "removeTicket(JLnet/minecraft/server/level/Ticket;)Z", at = @At("RETURN"))
//$$     private void dds$observedPlayerTicketRemove(long chunk, Ticket ticket,
//$$                                                  CallbackInfoReturnable<Boolean> cir) {
//$$         dds$recordTicketMutation(chunk, ticket, false, cir.getReturnValue());
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.FakePlayerDistanceTicketStorageTrace")
public abstract class TicketStoragePlayerLoadingTraceMixin {}
//#endif
