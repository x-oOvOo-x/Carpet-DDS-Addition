/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply;

import java.util.UUID;

/**
 * Bounded geometry, never a claim of container ownership or permission.
 * 区域只是可选容器的几何边界，不能替代服务端权限校验。
 */
public final class MaterialSupplyRegion {
    public static final int MAX_SPAN=64,MAX_VOLUME=16384;
    public final String id,dimension;
    public final int minX,minY,minZ,maxX,maxY,maxZ;

    public MaterialSupplyRegion(String id,String dimension,int x1,int y1,int z1,int x2,int y2,int z2){
        if(id==null||!validUuid(id))throw new IllegalArgumentException("Invalid material area id");
        if(dimension==null||!dimension.matches("[a-z0-9._-]+:[a-z0-9/._-]+"))
            throw new IllegalArgumentException("Invalid dimension");
        long dx=Math.abs((long)x2-x1)+1,dy=Math.abs((long)y2-y1)+1,dz=Math.abs((long)z2-z1)+1;
        if(dx>MAX_SPAN||dy>MAX_SPAN||dz>MAX_SPAN||dx*dy*dz>MAX_VOLUME)
            throw new IllegalArgumentException("Material area exceeds safety limits");
        this.id=id;this.dimension=dimension;
        minX=Math.min(x1,x2);minY=Math.min(y1,y2);minZ=Math.min(z1,z2);
        maxX=Math.max(x1,x2);maxY=Math.max(y1,y2);maxZ=Math.max(z1,z2);
    }
    private static boolean validUuid(String value){
        try{return UUID.fromString(value).toString().equals(value);}catch(IllegalArgumentException error){return false;}
    }
}
