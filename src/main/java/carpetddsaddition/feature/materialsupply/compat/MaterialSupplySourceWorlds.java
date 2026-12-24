/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply.compat;

import carpetddsaddition.feature.materialsupply.MaterialSupplySelection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.server.level.ServerLevel;

/**
 * Resolve real server worlds from the accepted active-group region dimensions.
 * Never loads chunks or trusts a client-supplied destination world.
 * 根据已验证的活跃区域定位真实服务端维度，不加载区块，也不接受任意客户端来源维度。
 */
public final class MaterialSupplySourceWorlds {
    private MaterialSupplySourceWorlds(){}

    public static List<ServerLevel> forSelection(ServerLevel playerLevel,
                                                 MaterialSupplySelection selection){
        if(playerLevel==null||playerLevel.getServer()==null||selection==null)
            return Collections.emptyList();
        List<ServerLevel> result=new ArrayList<>();
//#if MC >= 11600
//$$         for(String dimension:selection.activeDimensions()){
//$$             for(ServerLevel level:playerLevel.getServer().getAllLevels()){
//$$                 if(dimension.equals(MaterialSupplyWorldScan.dimensionId(level))){
//$$                     result.add(level);
//$$                     break;
//$$                 }
//$$             }
//$$         }
//#endif
        return Collections.unmodifiableList(result);
    }
}
