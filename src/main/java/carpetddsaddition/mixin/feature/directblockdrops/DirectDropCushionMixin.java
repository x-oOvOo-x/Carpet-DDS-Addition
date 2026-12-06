/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.directblockdrops;

//#if MC >= 260300
//$$ import carpetddsaddition.feature.directblockdrops.DirectDropContext;
//$$ import carpetddsaddition.feature.directblockdrops.DirectDropEntityDamage;
//$$ import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
//$$ import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.world.damagesource.DamageSource;
//$$ import net.minecraft.world.entity.decoration.Cushion;
//$$ import org.spongepowered.asm.mixin.Mixin;
//#else
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 260300
//$$ /**
//$$  * Scopes 26.3 direct cushion damage; support loss, fire and lightning stay vanilla.
//$$  * 仅追踪 26.3 玩家直接破坏坐垫，失撑、火焰及雷击仍按原版处理。
//$$  */
//$$ @Mixin(Cushion.class)
//$$ public abstract class DirectDropCushionMixin {
//$$     @WrapMethod(method = "hurtServer")
//$$     private boolean dds$collectDirectCushionDamage(ServerLevel level, DamageSource source,
//$$                                               float amount, Operation<Boolean> original) {
//$$         try (DirectDropContext.Scope ignored = DirectDropEntityDamage.enter(source)) {
//$$             return original.call(level, source, amount);
//$$         }
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.DirectDropCushionTarget")
public abstract class DirectDropCushionMixin {}
//#endif
