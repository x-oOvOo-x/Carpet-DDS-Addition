/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.mixin.feature.snifferegg;

import org.spongepowered.asm.mixin.Mixin;

//#if MC >= 12001
//$$ import carpetddsaddition.feature.snifferegg.SnifferEggHatchingRestriction;
//$$ import net.minecraft.core.BlockPos;
//$$ import net.minecraft.core.registries.Registries;
//#if MC >= 12111
//$$ import net.minecraft.resources.Identifier;
//#else
//$$ import net.minecraft.resources.ResourceLocation;
//#endif
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.tags.TagKey;
//$$ import net.minecraft.util.RandomSource;
//$$ import net.minecraft.world.level.block.Block;
//$$ import net.minecraft.world.level.block.SnifferEggBlock;
//$$ import net.minecraft.world.level.block.state.BlockState;
//$$ import org.spongepowered.asm.mixin.injection.At;
//$$ import org.spongepowered.asm.mixin.injection.Inject;
//$$ import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#else
import org.spongepowered.asm.mixin.Pseudo;
//#endif

//#if MC >= 12001
//$$ @Mixin(SnifferEggBlock.class)
//$$ public abstract class SnifferEggBlockMixin {
//#if MC >= 12111
//$$     private static final TagKey<Block> DDS_HATCHABLE = TagKey.create(
//$$             Registries.BLOCK, Identifier.fromNamespaceAndPath("carpetddsaddition", "sniffer_egg_hatchable"));
//#elseif MC >= 12101
//$$     private static final TagKey<Block> DDS_HATCHABLE = TagKey.create(
//$$             Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("carpetddsaddition", "sniffer_egg_hatchable"));
//#else
//$$     private static final TagKey<Block> DDS_HATCHABLE = TagKey.create(
//$$             Registries.BLOCK, new ResourceLocation("carpetddsaddition", "sniffer_egg_hatchable"));
//#endif
//$$
//$$     @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
//$$     private void dds$restrictHatching(BlockState state, ServerLevel level, BlockPos pos,
//$$                                      RandomSource random, CallbackInfo ci) {
//$$         if (!SnifferEggHatchingRestriction.enabled()
//$$                 || level.getBlockState(pos.below()).is(DDS_HATCHABLE)) return;
//$$
//$$         // A recheck preserves the crack stage without adding a world-wide scan.
//$$         // Stagger bulk placements so repeated checks do not all land on one tick.
//$$         if (level.getBlockState(pos).getBlock() == (Object) this) {
//$$             level.scheduleTick(pos, (SnifferEggBlock) (Object) this,
//$$                     100 + Math.floorMod(pos.hashCode(), 40));
//$$         }
//$$         ci.cancel();
//$$     }
//$$ }
//#else
@Pseudo
@Mixin(targets = "carpetddsaddition.disabled.snifferegg.SnifferEggBlock")
public abstract class SnifferEggBlockMixin {}
//#endif
