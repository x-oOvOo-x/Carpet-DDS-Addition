/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Validates an active group against its explicitly transmitted region definitions.
 * 验证活跃来源组的区域引用，禁止隐式扩大到所有已保存区域。
 */
public final class MaterialSupplySelection {
    public static final int MAX_AREAS=32,MAX_GROUPS=16;
    private final List<MaterialSupplyRegion> active;

    public MaterialSupplySelection(List<MaterialSupplyRegion> regions,List<Group> groups,String activeGroupId){
        if(regions==null||groups==null||regions.size()>MAX_AREAS||groups.size()>MAX_GROUPS)
            throw new IllegalArgumentException("Invalid selection size");
        Map<String,MaterialSupplyRegion> byId=new LinkedHashMap<>();
        for(MaterialSupplyRegion area:regions){
            if(area==null||byId.putIfAbsent(area.id,area)!=null)
                throw new IllegalArgumentException("Duplicate material region");
        }
        Map<String,Group> byGroup=new LinkedHashMap<>();
        for(Group group:groups){
            if(group==null||byGroup.putIfAbsent(group.id,group)!=null)
                throw new IllegalArgumentException("Duplicate material group");
            for(String id:group.areaIds)if(!byId.containsKey(id))
                throw new IllegalArgumentException("Unknown region referenced by group");
        }
        if(activeGroupId!=null&&!byGroup.containsKey(activeGroupId))
            throw new IllegalArgumentException("Unknown active source group");
        List<MaterialSupplyRegion> selected=new ArrayList<>();
        Group group=byGroup.get(activeGroupId);
        if(group!=null)for(String id:group.areaIds)selected.add(byId.get(id));
        active=Collections.unmodifiableList(selected);
    }

    /** Only dimensions explicitly included in the active group are eligible.
     * 仅活跃来源组声明的维度可作为取材目标。
     */
    public List<String> activeDimensions(){
        LinkedHashSet<String> dimensions=new LinkedHashSet<>();
        for(MaterialSupplyRegion area:active)dimensions.add(area.dimension);
        return Collections.unmodifiableList(new ArrayList<>(dimensions));
    }

    public List<MaterialSupplyRegion> activeRegions(String dimension){
        if(dimension==null)return Collections.emptyList();
        List<MaterialSupplyRegion> result=new ArrayList<>();
        for(MaterialSupplyRegion area:active)if(dimension.equals(area.dimension))result.add(area);
        return Collections.unmodifiableList(result);
    }
    public static final class Group {
        public final String id;
        public final List<String> areaIds;
        public Group(String id,List<String> members){
            if(id==null||!validUuid(id)||members==null||members.size()>MAX_AREAS
                    ||members.contains(null)||new LinkedHashSet<>(members).size()!=members.size())
                throw new IllegalArgumentException("Invalid source group");
            this.id=id;areaIds=Collections.unmodifiableList(new ArrayList<>(members));
        }
    }
    private static boolean validUuid(String text){
        try{return UUID.fromString(text).toString().equals(text);}catch(IllegalArgumentException error){return false;}
    }
}
