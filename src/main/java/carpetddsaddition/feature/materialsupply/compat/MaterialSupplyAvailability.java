/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply.compat;

/**
 * Shared minimum-version boundary for warehouse protocol and access.
 * 远程仓库协议和取材授权共用最低版本门禁。
 */
public final class MaterialSupplyAvailability {
    private MaterialSupplyAvailability(){}

    public static boolean isSupported(){
        //#if MC >= 12111
        //$$ return true;
        //#else
        return false;
        //#endif
    }
}
