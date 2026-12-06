/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.fakeplayerdistance;

//#if MC >= 12104 && MC < 12105
//$$ import net.minecraft.server.level.Ticket;
//$$ import org.spongepowered.asm.mixin.Mixin;
//$$ import org.spongepowered.asm.mixin.gen.Accessor;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 12104 && MC < 12105
//$$ @Mixin(Ticket.class)
//$$ public interface LegacySimulationTicketKeyAccessor {
//$$     @Accessor("key") Object dds$getKey();
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.LegacySimulationTicketKey")
public interface LegacySimulationTicketKeyAccessor {}
//#endif
