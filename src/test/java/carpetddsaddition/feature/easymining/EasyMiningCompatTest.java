/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.easymining;

import carpetddsaddition.feature.easymining.compat.EasyMiningCompat;
import net.minecraft.SharedConstants;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.tags.TagLoader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

final class EasyMiningCompatTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        // Tool components resolve their block tags from the vanilla data pack.
        // 工具组件依赖原版数据包中的方块标签。
        try (var resources = new MultiPackResourceManager(PackType.SERVER_DATA,
                List.of(ServerPacksSource.createVanillaPackSource()))) {
            var registries = new RegistryAccess.ImmutableRegistryAccess(List.of(BuiltInRegistries.BLOCK));
            TagLoader.loadTagsForExistingRegistries(resources, registries).forEach(tags -> tags.apply());
        }
        assertTrue(new ItemStack(Items.DIAMOND_PICKAXE).isCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState()),
                "Vanilla tool tags must be loaded");
    }

    @Test
    void obsidianModesDoNotOverlap() {
        assertTrue(EasyMiningCompat.isObsidian(Blocks.OBSIDIAN.defaultBlockState()));
        assertFalse(EasyMiningCompat.isObsidian(Blocks.CRYING_OBSIDIAN.defaultBlockState()));
        assertTrue(EasyMiningCompat.isCryingObsidian(Blocks.CRYING_OBSIDIAN.defaultBlockState()));
        assertFalse(EasyMiningCompat.isCryingObsidian(Blocks.OBSIDIAN.defaultBlockState()));
    }

    @Test
    void deepslateIncludesDeepOresButExcludesUnrelatedAndBuildingBlocks() {
        assertTrue(EasyMiningCompat.isDeepslate(Blocks.DEEPSLATE.defaultBlockState()));
        for (Block block : new Block[]{Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.DEEPSLATE_COPPER_ORE}) {
            assertTrue(EasyMiningCompat.isDeepslate(block.defaultBlockState()));
            assertTrue(EasyMiningCompat.isOre(block.defaultBlockState()));
        }
        for (Block block : new Block[]{Blocks.STONE, Blocks.OAK_LOG, Blocks.DIAMOND_ORE,
                Blocks.COBBLED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS}) {
            assertFalse(EasyMiningCompat.isDeepslate(block.defaultBlockState()), block.toString());
        }
    }

    @Test
    void oresUseBlockIdentityInsteadOfSubstringMatching() {
        for (Block block : new Block[]{Blocks.COAL_ORE, Blocks.IRON_ORE, Blocks.COPPER_ORE,
                Blocks.GOLD_ORE, Blocks.REDSTONE_ORE, Blocks.EMERALD_ORE, Blocks.LAPIS_ORE,
                Blocks.DIAMOND_ORE, Blocks.NETHER_GOLD_ORE, Blocks.NETHER_QUARTZ_ORE}) {
            assertTrue(EasyMiningCompat.isOre(block.defaultBlockState()), block.toString());
        }
        for (Block block : new Block[]{Blocks.SPORE_BLOSSOM, Blocks.ANCIENT_DEBRIS,
                Blocks.RAW_IRON_BLOCK, Blocks.IRON_BLOCK, Blocks.DEEPSLATE, Blocks.BEDROCK}) {
            assertFalse(EasyMiningCompat.isOre(block.defaultBlockState()), block.toString());
        }
    }

    @Test
    void allIsTheUnionAndPreservesUnselectedBlocks() {
        ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
        int all = EasyMining.parse("all");
        int combined = EasyMining.parse("obsidian,crying_obsidian,deepslate,ores");
        for (Block block : new Block[]{Blocks.OBSIDIAN, Blocks.CRYING_OBSIDIAN}) {
            assertEquals(3.0F, EasyMining.adjustHardness(all, block.defaultBlockState(), pick, 50.0F));
            assertEquals(3.0F, EasyMining.adjustHardness(combined, block.defaultBlockState(), pick, 50.0F));
        }
        for (Block block : new Block[]{Blocks.DEEPSLATE, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE}) {
            assertEquals(1.5F, EasyMining.adjustHardness(all, block.defaultBlockState(), pick, 4.5F));
        }
        for (Block block : new Block[]{Blocks.NETHER_GOLD_ORE, Blocks.NETHER_QUARTZ_ORE}) {
            assertEquals(0.4F, EasyMining.adjustHardness(all, block.defaultBlockState(), pick, 3.0F));
        }
        for (Block block : new Block[]{Blocks.STONE, Blocks.DIRT, Blocks.OAK_LOG, Blocks.ANCIENT_DEBRIS,
                Blocks.COBBLED_DEEPSLATE, Blocks.POLISHED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS, Blocks.RAW_IRON_BLOCK}) {
            assertEquals(50.0F, EasyMining.adjustHardness(all, block.defaultBlockState(), pick, 50.0F));
        }
    }

    @Test
    void correctToolAndHarvestLevelAreRequired() {
        int all = EasyMining.parse("all");
        for (ItemStack tool : new ItemStack[]{ItemStack.EMPTY, new ItemStack(Items.DIAMOND_SHOVEL),
                new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.GOLDEN_PICKAXE)}) {
            assertEquals(50.0F, EasyMining.adjustHardness(all, Blocks.OBSIDIAN.defaultBlockState(), tool, 50.0F));
        }
        assertEquals(3.0F, EasyMining.adjustHardness(all, Blocks.OBSIDIAN.defaultBlockState(),
                new ItemStack(Items.DIAMOND_PICKAXE), 50.0F));
        assertEquals(1.5F, EasyMining.adjustHardness(all, Blocks.DEEPSLATE.defaultBlockState(),
                new ItemStack(Items.WOODEN_PICKAXE), 3.0F));
        assertEquals(3.0F, EasyMining.adjustHardness(all, Blocks.DIAMOND_ORE.defaultBlockState(),
                new ItemStack(Items.WOODEN_PICKAXE), 3.0F));
        assertEquals(0.4F, EasyMining.adjustHardness(all, Blocks.NETHER_GOLD_ORE.defaultBlockState(),
                new ItemStack(Items.WOODEN_PICKAXE), 3.0F));
    }

    @Test
    void overlappingSelectionsAndLowerEffectiveHardnessNeverCompound() {
        ItemStack pick = new ItemStack(Items.DIAMOND_PICKAXE);
        for (String mode : new String[]{"deepslate", "ores", "deepslate,ores", "all"}) {
            assertEquals(1.5F, EasyMining.adjustHardness(EasyMining.parse(mode),
                    Blocks.DEEPSLATE_DIAMOND_ORE.defaultBlockState(), pick, 4.5F));
        }
        int obsidian = EasyMining.parse("obsidian");
        assertEquals(50.0F, EasyMining.adjustHardness(obsidian, Blocks.CRYING_OBSIDIAN.defaultBlockState(), pick, 50.0F));
        assertEquals(3.0F, EasyMining.adjustHardness(obsidian, Blocks.OBSIDIAN.defaultBlockState(), pick, 3.0F));
        assertEquals(1.5F, EasyMining.adjustHardness(obsidian, Blocks.OBSIDIAN.defaultBlockState(), pick, 1.5F));
        assertEquals(50.0F, EasyMining.adjustHardness(EasyMining.parse("all,unknown"),
                Blocks.OBSIDIAN.defaultBlockState(), pick, 50.0F));
    }
}
