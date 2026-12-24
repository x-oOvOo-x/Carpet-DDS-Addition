/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Strict, bounded wire encoding for the client's currently active region group.
 * A validated profile is geometry only, not inventory authority.
 * 仅传输活跃组内的有界区域定义；合法配置不等于获得取材权限。
 */
public final class MaterialSupplyProfileWire {
    public static final int FORMAT=2,LEGACY_FORMAT=1,MAX_ENCODED=8192;
    private MaterialSupplyProfileWire(){}

    public static final class Snapshot {
        public final String activeGroupId;
        public final MaterialSupplySelection selection;
        public final int regionCount;
        private Snapshot(String id,MaterialSupplySelection selection,int count){
            activeGroupId=id;this.selection=selection;regionCount=count;
        }
    }

    public static Snapshot decode(int format,String activeGroupId,String encoded){
        if((format!=FORMAT&&format!=LEGACY_FORMAT)||activeGroupId==null||encoded==null||encoded.length()>MAX_ENCODED)
            throw new IllegalArgumentException("Unsupported material supply profile");
        if(activeGroupId.isEmpty()){
            if(!encoded.isEmpty())throw new IllegalArgumentException("Inactive group must have no regions");
            return new Snapshot(null,new MaterialSupplySelection(
                    Collections.emptyList(),Collections.emptyList(),null),0);
        }
        if(!validId(activeGroupId))throw new IllegalArgumentException("Invalid active group");
        String[] rows=encoded.isEmpty()?new String[0]:encoded.split(";",-1);
        if(rows.length>MaterialSupplySelection.MAX_AREAS)
            throw new IllegalArgumentException("Too many active regions");
        List<MaterialSupplyRegion> regions=new ArrayList<>();
        List<String> members=new ArrayList<>();
        Set<String> seen=new HashSet<>();
        for(String row:rows){
            String[] fields=row.split(",",-1);
            if(fields.length!=8||!validId(fields[0])||!seen.add(fields[0]))
                throw new IllegalArgumentException("Invalid or duplicate region");
            int[] coords=new int[6];
            for(int i=0;i<coords.length;i++){
                try{coords[i]=Integer.parseInt(fields[i+2]);}
                catch(NumberFormatException error){throw new IllegalArgumentException("Invalid region coordinate",error);}
            }
            MaterialSupplyRegion region=new MaterialSupplyRegion(fields[0],fields[1],
                    coords[0],coords[1],coords[2],coords[3],coords[4],coords[5]);
            regions.add(region);members.add(region.id);
        }
        MaterialSupplySelection.Group group=new MaterialSupplySelection.Group(activeGroupId,members);
        return new Snapshot(activeGroupId,new MaterialSupplySelection(regions,
                Collections.singletonList(group),activeGroupId),regions.size());
    }

    private static boolean validId(String text){
        try{return UUID.fromString(text).toString().equals(text);}
        catch(IllegalArgumentException error){return false;}
    }
}
