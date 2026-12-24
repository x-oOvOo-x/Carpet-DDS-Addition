/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Pure bounded traversal for a validated active group. The returned cursor
 * advances across requests instead of repeatedly scanning the first 4096 blocks.
 * No chunk loading, inventory reads or item mutation belongs here.
 * 只访问有界、已加载位置；游标跨请求推进，防止区域后半段长期无法取材。
 */
public final class MaterialSupplyScan {
    public static final int MAX_POSITIONS=4096,MAX_CONTAINERS=128;
    public static final long MAX_NANOS=5_000_000L;
    private MaterialSupplyScan(){}

    @FunctionalInterface public interface ChunkLoaded {
        boolean test(int chunkX,int chunkZ);
    }
    @FunctionalInterface public interface ContainerAt {
        boolean test(int x,int y,int z);
    }
    @FunctionalInterface public interface ChunkPositions {
        /** Empty: no candidates/unloaded; null: dense chunk, use coordinate fallback. */
        List<Position> get(int chunkX,int chunkZ);
    }
    public enum Status {COMPLETE, BUDGET_EXHAUSTED}
    public static final class Position {
        public final int x,y,z;
        public Position(int x,int y,int z){this.x=x;this.y=y;this.z=z;}
        @Override public boolean equals(Object o){
            if(!(o instanceof Position))return false;
            Position p=(Position)o;return x==p.x&&y==p.y&&z==p.z;
        }
        @Override public int hashCode(){int h=x;h=31*h+y;return 31*h+z;}
    }
    public static final class Result {
        public final Status status;
        public final List<Position> containers;
        public final int positionsVisited;
        public final long nextCursor;
        private Result(Status status,List<Position> containers,int visited,long cursor){
            this.status=status;this.containers=Collections.unmodifiableList(containers);
            positionsVisited=visited;nextCursor=cursor;
        }
    }

    /** Preserve the original one-shot API for callers not retaining scan progress. */
    public static Result find(List<MaterialSupplyRegion> activeRegions,String dimension,
                              ChunkLoaded chunkLoaded,ContainerAt containerAt){
        return find(activeRegions,dimension,chunkLoaded,containerAt,0L);
    }

    /**
     * Cursor is a logical coordinate offset in the current dimension's active
     * regions, ordered by group member then Y/Z/X. It is not a permission or a
     * cached container. A continuation stops at the end instead of wrapping.
     * Callers must discard it on group/dimension/session change.
     * 续扫到区域末尾即完成，不在同一次搜索中循环。
     */
    public static Result find(List<MaterialSupplyRegion> activeRegions,String dimension,
                              ChunkLoaded chunkLoaded,ContainerAt containerAt,long startCursor){
        if(activeRegions==null||activeRegions.size()>MaterialSupplySelection.MAX_AREAS
                ||dimension==null||chunkLoaded==null||containerAt==null||startCursor<0)
            throw new IllegalArgumentException("Invalid scan request");

        List<MaterialSupplyRegion> regions=new ArrayList<>();
        long total=0;
        for(MaterialSupplyRegion area:activeRegions){
            if(area==null)throw new IllegalArgumentException("Invalid region");
            if(!dimension.equals(area.dimension))continue;
            regions.add(area);
            total+=volume(area);
        }
        if(total==0)
            return new Result(Status.COMPLETE,new ArrayList<>(),0,0L);

        long cursor=startCursor%total,offset=cursor;
        int areaIndex=0;
        while(offset>=volume(regions.get(areaIndex)))
            offset-=volume(regions.get(areaIndex++));

        long started=System.nanoTime();
        int examined=0;
        Set<Position> seen=new HashSet<>();
        Map<Long,Boolean> chunks=new HashMap<>();
        List<Position> containers=new ArrayList<>();
        while(cursor<total){
            // Check *before* probing another coordinate; overlapping regions must
            // not allow unlimited work merely because seen.size() stays small.
            if(examined>=MAX_POSITIONS||containers.size()>=MAX_CONTAINERS
                    ||System.nanoTime()-started>MAX_NANOS)
                return new Result(Status.BUDGET_EXHAUSTED,containers,seen.size(),cursor);
            MaterialSupplyRegion area=regions.get(areaIndex);
            int width=area.maxX-area.minX+1;
            int depth=area.maxZ-area.minZ+1;
            int x=area.minX+(int)(offset%width);
            int z=area.minZ+(int)((offset/width)%depth);
            int y=area.minY+(int)(offset/(width*depth));

            examined++;
            cursor++;
            Position position=new Position(x,y,z);
            boolean duplicate=earlierRegion(regions,areaIndex,position);
            offset++;
            if(offset==volume(area)){
                offset=0;
                areaIndex++;
            }

            if(duplicate||!seen.add(position))continue;
            long chunk=((long)(x>>4)<<32)^((z>>4)&0xffffffffL);
            Boolean loaded=chunks.get(chunk);
            if(loaded==null){
                loaded=chunkLoaded.test(x>>4,z>>4);
                chunks.put(chunk,loaded);
            }
            if(loaded&&containerAt.test(x,y,z))containers.add(position);
        }
        return new Result(Status.COMPLETE,containers,seen.size(),0L);
    }

    /**
     * Chunk-partitioned discovery. The cursor is an offset in a stable geometry,
     * not an index into a mutable block-entity collection. No inventory is cached.
     * A complete scan returns zero; continuation never wraps within a search.
     */
    public static Result findIndexed(List<MaterialSupplyRegion> activeRegions,String dimension,
                                     ChunkPositions indexed,ContainerAt containerAt,long startCursor){
        if(activeRegions==null||activeRegions.size()>MaterialSupplySelection.MAX_AREAS
                ||dimension==null||indexed==null||containerAt==null||startCursor<0)
            throw new IllegalArgumentException("Invalid scan request");
        long started=System.nanoTime();
        List<MaterialSupplyRegion> regions=new ArrayList<>();
        List<Slice> slices=new ArrayList<>();
        long total=0;
        for(MaterialSupplyRegion area:activeRegions){
            if(area==null)throw new IllegalArgumentException("Invalid region");
            if(!dimension.equals(area.dimension))continue;
            int owner=regions.size();
            regions.add(area);
            for(int cz=area.minZ>>4;cz<=area.maxZ>>4;cz++)
                for(int cx=area.minX>>4;cx<=area.maxX>>4;cx++){
                    Slice slice=new Slice(area,owner,cx,cz);
                    slices.add(slice);
                    total+=slice.volume;
                }
        }
        if(total==0)return new Result(Status.COMPLETE,new ArrayList<>(),0,0L);
        long cursor=startCursor%total,base=0;
        int visited=0;
        List<Position> containers=new ArrayList<>();
        Map<Long,List<Position>> indexes=new HashMap<>();
        for(Slice slice:slices){
            long end=base+slice.volume;
            if(cursor>=end){base=end;continue;}
            if(visited>=MAX_POSITIONS||containers.size()>=MAX_CONTAINERS
                    ||System.nanoTime()-started>MAX_NANOS)
                return new Result(Status.BUDGET_EXHAUSTED,containers,visited,cursor);
            long key=((long)slice.cx<<32)^(slice.cz&0xffffffffL);
            if(!indexes.containsKey(key)){
                List<Position> positions=indexed.get(slice.cx,slice.cz);
                if(positions!=null){
                    positions=new ArrayList<>(positions);
                    positions.sort(Comparator.comparingInt((Position p)->p.y)
                            .thenComparingInt(p->p.z).thenComparingInt(p->p.x));
                }
                indexes.put(key,positions);
            }
            List<Position> positions=indexes.get(key);
            if(positions==null){
                // Dense chunks retain the original bounded coordinate probes.
                while(cursor<end){
                    if(visited>=MAX_POSITIONS||containers.size()>=MAX_CONTAINERS
                            ||System.nanoTime()-started>MAX_NANOS)
                        return new Result(Status.BUDGET_EXHAUSTED,containers,visited,cursor);
                    Position pos=slice.position((int)(cursor-base));
                    visited++;cursor++;
                    if(!earlierRegion(regions,slice.owner,pos)&&containerAt.test(pos.x,pos.y,pos.z))
                        containers.add(pos);
                }
            }else{
                visited++; // even an empty/unloaded slice consumes work
                for(Position pos:positions){
                    if(cursor>=end)break;
                    if(visited>=MAX_POSITIONS||containers.size()>=MAX_CONTAINERS
                            ||System.nanoTime()-started>MAX_NANOS)
                        return new Result(Status.BUDGET_EXHAUSTED,containers,visited,cursor);
                    visited++;
                    int offset=slice.offset(pos);
                    if(offset<0||base+offset<cursor)continue;
                    cursor=base+offset+1;
                    if(!earlierRegion(regions,slice.owner,pos)&&containerAt.test(pos.x,pos.y,pos.z))
                        containers.add(pos);
                }
                cursor=end;
            }
            base=end;
        }
        return new Result(Status.COMPLETE,containers,visited,0L);
    }

    private static boolean earlierRegion(List<MaterialSupplyRegion> regions,int owner,Position p){
        for(int i=0;i<owner;i++){
            MaterialSupplyRegion a=regions.get(i);
            if(p.x>=a.minX&&p.x<=a.maxX&&p.y>=a.minY&&p.y<=a.maxY&&p.z>=a.minZ&&p.z<=a.maxZ)
                return true;
        }
        return false;
    }

    private static final class Slice {
        final int owner,cx,cz,minX,minY,minZ,maxX,maxY,maxZ,width,depth,volume;
        Slice(MaterialSupplyRegion a,int owner,int cx,int cz){
            this.owner=owner;this.cx=cx;this.cz=cz;
            minX=Math.max(a.minX,cx<<4);maxX=Math.min(a.maxX,(cx<<4)+15);
            minZ=Math.max(a.minZ,cz<<4);maxZ=Math.min(a.maxZ,(cz<<4)+15);
            minY=a.minY;maxY=a.maxY;
            width=maxX-minX+1;depth=maxZ-minZ+1;
            volume=width*depth*(maxY-minY+1);
        }
        int offset(Position p){
            if(p.x<minX||p.x>maxX||p.y<minY||p.y>maxY||p.z<minZ||p.z>maxZ)return -1;
            return ((p.y-minY)*depth+p.z-minZ)*width+p.x-minX;
        }
        Position position(int offset){
            return new Position(minX+offset%width,minY+offset/(width*depth),minZ+offset/width%depth);
        }
    }

    private static long volume(MaterialSupplyRegion area){
        return (long)(area.maxX-area.minX+1)
                *(area.maxY-area.minY+1)*(area.maxZ-area.minZ+1);
    }
}
