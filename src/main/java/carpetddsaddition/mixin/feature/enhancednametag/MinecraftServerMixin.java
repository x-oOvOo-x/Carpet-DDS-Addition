/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026  DDS and contributors
 *
 * Carpet DDS Addition is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Carpet DDS Addition is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Carpet DDS Addition.  If not, see <https://www.gnu.org/licenses/>.
 */
package carpetddsaddition.mixin.feature.enhancednametag;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

//#if MC >= 11904
//$$ import carpetddsaddition.feature.enhancednametag.compat.BlockAnnotationTracker;
//$$ import carpetddsaddition.feature.enhancednametag.compat.EnhancedNameTagSavedData;
//$$ import net.minecraft.server.MinecraftServer;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//$$ import java.util.function.BooleanSupplier;
//#endif

//#if MC >= 11904
//$$ // Updates annotation display tracking at the server tick boundary.
//$$ // 在服务端刻末更新方块注释显示状态。
//$$ @Mixin(MinecraftServer.class)
//#else
@Pseudo
@Mixin(targets = "net.minecraft.world.entity.Display")
//#endif
public abstract class MinecraftServerMixin {
    //#if MC >= 11904
    //$$ @Inject(method = "tickServer", at = @At("TAIL"))
    //$$ private void carpetDDSAddition$enhancedNameTagTracker(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
    //$$     MinecraftServer server = (MinecraftServer) (Object) this;
    //$$     EnhancedNameTagSavedData.ensureLoaded(server);
    //$$     BlockAnnotationTracker.tick(server);
    //$$ }
    //#endif
}
