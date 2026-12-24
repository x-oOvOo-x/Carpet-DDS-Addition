/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply.compat;

import carpetddsaddition.feature.materialsupply.MaterialSupplySmsPolicy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
//#if MC >= 11903
//$$ import net.minecraft.core.registries.BuiltInRegistries;
//#else
import net.minecraft.core.Registry;
//#endif
//#if MC >= 12111
//$$ import net.minecraft.resources.Identifier;
//#else
import net.minecraft.resources.ResourceLocation;
//#endif

/** Version boundary for resolving a client-supplied registry identifier. */
public final class MaterialSupplySmsItemCompat {
    private MaterialSupplySmsItemCompat() {}

    public static Item resolve(String itemId) {
        if (!MaterialSupplySmsPolicy.validItemId(itemId)) return null;
        //#if MC >= 12111
        //$$ Identifier id = Identifier.tryParse(itemId);
        //$$ Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.getValue(id);
        //$$ return item == Items.AIR ? null : item;
        //#else
        //#if MC >= 12103
        //$$ ResourceLocation id = ResourceLocation.tryParse(itemId);
        //$$ Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.getValue(id);
        //$$ return item == Items.AIR ? null : item;
        //#else
        //#if MC >= 11903
        //$$ ResourceLocation id = ResourceLocation.tryParse(itemId);
        //$$ Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
        //$$ return item == Items.AIR ? null : item;
        //#else
        return null;
        //#endif
        //#endif
        //#endif
    }
}
