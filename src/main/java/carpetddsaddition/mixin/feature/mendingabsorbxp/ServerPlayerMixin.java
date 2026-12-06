/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 *
 * Carpet DDS Addition is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Carpet DDS Addition is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Carpet DDS Addition. If not, see <https://www.gnu.org/licenses/>.
 */

package carpetddsaddition.mixin.feature.mendingabsorbxp;

import carpetddsaddition.feature.mendingabsorbxp.MendingAbsorbXp;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Applies Mending XP behavior during player ticks and clears state on death.
// 玩家刻执行修补逻辑，死亡时清理状态。
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void carpetDDSAddition$mendingAbsorbXp(CallbackInfo ci) {
        MendingAbsorbXp.tick((ServerPlayer) (Object) this);
    }

    @Inject(method = "die", at = @At("HEAD"))
    private void carpetDDSAddition$settleMendingXpOnDeath(DamageSource source, CallbackInfo ci) {
        MendingAbsorbXp.onDeath((ServerPlayer) (Object) this);
    }
}
