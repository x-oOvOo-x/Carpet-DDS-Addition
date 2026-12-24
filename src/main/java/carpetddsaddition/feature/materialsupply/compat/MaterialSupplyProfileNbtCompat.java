/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/**
 * NBT access boundary for pre- and post-1.21.5 Minecraft mappings.
 * 统一不同游戏版本读取 NBT 数据字段的差异。
 */
public final class MaterialSupplyProfileNbtCompat {
    private static final int INT_TAG=3;
    private static final int LONG_TAG=4;
    private static final int STRING_TAG=8;

    private MaterialSupplyProfileNbtCompat(){}

    public static int intOr(CompoundTag data,String key,int fallback){
        //#if MC >= 12105
        //$$ return data.getIntOr(key,fallback);
        //#else
        return data.contains(key)?data.getInt(key):fallback;
        //#endif
    }
    public static long longOr(CompoundTag data,String key,long fallback){
        //#if MC >= 12105
        //$$ return data.getLongOr(key,fallback);
        //#else
        return data.contains(key)?data.getLong(key):fallback;
        //#endif
    }
    public static String stringOr(CompoundTag data,String key,String fallback){
        //#if MC >= 12105
        //$$ return data.getStringOr(key,fallback);
        //#else
        return data.contains(key)?data.getString(key):fallback;
        //#endif
    }

    private static boolean hasType(CompoundTag data,String key,int type){
        Tag value=data.get(key);
        return value!=null&&value.getId()==type;
    }

    public static boolean hasInt(CompoundTag data,String key){
        return hasType(data,key,INT_TAG);
    }

    public static boolean hasLong(CompoundTag data,String key){
        return hasType(data,key,LONG_TAG);
    }

    public static boolean hasString(CompoundTag data,String key){
        return hasType(data,key,STRING_TAG);
    }
}
