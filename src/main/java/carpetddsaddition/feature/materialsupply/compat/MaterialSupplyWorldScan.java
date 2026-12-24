/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply.compat;

import carpetddsaddition.feature.materialsupply.MaterialSupplyScan;
import carpetddsaddition.feature.materialsupply.MaterialSupplySelection;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
//#if MC >= 12111
//$$ import net.minecraft.world.level.chunk.LevelChunk;
//#endif
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;

/**
 * Main-thread, loaded-chunk-only discovery for material supply and read-only location.
 * Region scans and nearby location restrict sources to ordinary storage.
 * 主线程只扫描已加载区块；材料区域和附近定位均仅支持普通仓储容器。
 */
public final class MaterialSupplyWorldScan {
    private static final double NEARBY_RADIUS = 64.0;
    private static final int MAX_NEARBY_POSITIONS_PER_CHUNK = 512, MAX_NEARBY_CHUNKS_PER_STEP = 4;
    private static final long NEARBY_STEP_BUDGET_NANOS = 5_000_000L;

    private MaterialSupplyWorldScan(){}

    public static final class Source {
        public final MaterialSupplyScan.Position position;
        private final BlockEntity identity;
        private Source(MaterialSupplyScan.Position position,BlockEntity identity){
            this.position=position;this.identity=identity;
        }

        public boolean isPlacedShulker(){return identity instanceof ShulkerBoxBlockEntity;}

        /**
         * Resolve a candidate again before reading or transferring its inventory.
         * 每次读取或取材前重新检查区块与方块实体身份，拒绝过期结果。
         */
        public Container resolve(ServerLevel level){
            requireServerThread(level);
            BlockPos pos=new BlockPos(position.x,position.y,position.z);
            if(!level.hasChunkAt(pos)||level.getBlockEntity(pos)!=identity)return null;
            return isLocationContainer(identity)?(Container)identity:null;
        }
    }

    public enum Status {COMPLETE,BUDGET_EXHAUSTED,UNSUPPORTED_DIMENSION}

    public static final class Result {
        public final Status status;
        public final List<Source> sources;
        public final int positionsVisited;
        public final long nextCursor;
        public final boolean incomplete;

        private Result(Status status,List<Source> sources,int positionsVisited,long nextCursor){
            this(status,sources,positionsVisited,nextCursor,false);
        }

        private Result(Status status,List<Source> sources,int positionsVisited,long nextCursor,boolean incomplete){
            this.status=status;this.sources=Collections.unmodifiableList(sources);
            this.positionsVisited=positionsVisited;this.nextCursor=nextCursor;this.incomplete=incomplete;
        }
    }

    public static Result discover(ServerLevel level,MaterialSupplySelection selection){
        return discover(level,selection,0L);
    }

    /** Cursor is server-private, never supplied as a source selector by a client. */
    public static Result discover(ServerLevel level,MaterialSupplySelection selection,long cursor){
        requireServerThread(level);
        if(selection==null)throw new IllegalArgumentException("Missing active source selection");
        String dimension=dimensionId(level);
        if(dimension==null)
            return new Result(Status.UNSUPPORTED_DIMENSION,Collections.emptyList(),0,0L,true);
        // Capture identities during the bounded scan instead of scanning block entities twice.
        // 在限额扫描内记录物理容器身份；真正读取前仍须重新验证。
        Map<MaterialSupplyScan.Position,BlockEntity> observed=new HashMap<>();
        MaterialSupplyScan.ContainerAt probe=(x,y,z)->{
            BlockPos pos=new BlockPos(x,y,z);
            if(!level.hasChunkAt(pos))return false;
            BlockEntity entity=level.getBlockEntity(pos);
            if(!isOrdinaryStorage(entity))return false;
            observed.put(new MaterialSupplyScan.Position(x,y,z),entity);
            return true;
        };
        //#if MC >= 12111
        //$$ MaterialSupplyScan.Result scan=MaterialSupplyScan.findIndexed(selection.activeRegions(dimension),
        //$$         dimension,(cx,cz)->indexedPositions(level,cx,cz),probe,cursor);
        //#else
        MaterialSupplyScan.Result scan=MaterialSupplyScan.find(selection.activeRegions(dimension),
                dimension,(cx,cz)->level.getChunkSource().hasChunk(cx,cz),probe,cursor);
        //#endif
        List<Source> sources=new ArrayList<>();
        for(MaterialSupplyScan.Position pos:scan.containers){
            BlockEntity entity=observed.get(pos);
            if(entity!=null)sources.add(new Source(pos,entity));
        }
        return new Result(scan.status==MaterialSupplyScan.Status.COMPLETE
                ?Status.COMPLETE:Status.BUDGET_EXHAUSTED,sources,scan.positionsVisited,scan.nextCursor);
    }

    /**
     * Search the player's current-dimension vicinity, independent of material areas.
     * The cursor advances one loaded chunk at a time; unloaded chunks are never requested.
     * 按玩家当前位置搜索当前维度附近 64 格内已加载区块，不读取材料区域配置，也不加载区块。
     */
    //#if MC >= 12111
    //$$ public static Result discoverNearby(ServerLevel level,double centerX,double centerY,double centerZ,long cursor){
    //$$     requireServerThread(level);
    //$$     if(cursor<0||!Double.isFinite(centerX)||!Double.isFinite(centerY)||!Double.isFinite(centerZ))
    //$$         throw new IllegalArgumentException("Invalid nearby scan cursor or origin");
    //$$     String dimension=dimensionId(level);
    //$$     if(dimension==null)return new Result(Status.UNSUPPORTED_DIMENSION,Collections.emptyList(),0,0L,true);
    //$$     int minChunkX=((int)Math.floor(centerX-NEARBY_RADIUS))>>4;
    //$$     int maxChunkX=((int)Math.floor(centerX+NEARBY_RADIUS))>>4;
    //$$     int minChunkZ=((int)Math.floor(centerZ-NEARBY_RADIUS))>>4;
    //$$     int maxChunkZ=((int)Math.floor(centerZ+NEARBY_RADIUS))>>4;
    //$$     int width=maxChunkX-minChunkX+1,depth=maxChunkZ-minChunkZ+1;
    //$$     List<Long> chunks=new ArrayList<>(width*depth);
    //$$     for(int cx=minChunkX;cx<=maxChunkX;cx++){
    //$$         for(int cz=minChunkZ;cz<=maxChunkZ;cz++){
    //$$             double nearestX=Math.max(cx*16.0,Math.min(centerX,cx*16.0+16.0));
    //$$             double nearestZ=Math.max(cz*16.0,Math.min(centerZ,cz*16.0+16.0));
    //$$             double dx=nearestX-centerX,dz=nearestZ-centerZ;
    //$$             if(dx*dx+dz*dz<=NEARBY_RADIUS*NEARBY_RADIUS)
    //$$                 chunks.add(((long)cx<<32)|(cz&0xffffffffL));
    //$$         }
    //$$     }
    //$$     chunks.sort(Comparator.comparingDouble(key->{
    //$$         int cx=(int)(key>>32),cz=(int)(long)key;
    //$$         double dx=cx*16.0+8.0-centerX,dz=cz*16.0+8.0-centerZ;
    //$$         return dx*dx+dz*dz;
    //$$     }));
    //$$     int total=chunks.size();
    //$$     if(cursor>=total)return new Result(Status.COMPLETE,Collections.emptyList(),0,total);
    //$$     List<Source> sources=new ArrayList<>();
    //$$     boolean incomplete=false;
    //$$     int visited=0,chunksVisited=0;
    //$$     long next=cursor,started=System.nanoTime();
    //$$     while(next<total&&chunksVisited<MAX_NEARBY_CHUNKS_PER_STEP
    //$$             &&System.nanoTime()-started<NEARBY_STEP_BUDGET_NANOS){
    //$$         long packed=chunks.get((int)next++);
    //$$         int chunkX=(int)(packed>>32),chunkZ=(int)packed;
    //$$         LevelChunk chunk=level.getChunkSource().getChunkNow(chunkX,chunkZ);
    //$$         chunksVisited++;
    //$$         if(chunk==null)continue;
    //$$         Set<BlockPos> positions=chunk.getBlockEntitiesPos();
    //$$         int candidates=0;
    //$$         for(BlockPos pos:positions){
    //$$             if(System.nanoTime()-started>=NEARBY_STEP_BUDGET_NANOS){incomplete=true;break;}
    //$$             double dx=pos.getX()+0.5-centerX;
    //$$             double dy=pos.getY()+0.5-centerY;
    //$$             double dz=pos.getZ()+0.5-centerZ;
    //$$             if(dx*dx+dy*dy+dz*dz>NEARBY_RADIUS*NEARBY_RADIUS)continue;
    //$$             if(candidates>=MAX_NEARBY_POSITIONS_PER_CHUNK){incomplete=true;break;}
    //$$             candidates++;
    //$$             visited++;
    //$$             BlockEntity entity=level.getBlockEntity(pos);
    //$$             if(entity==null){incomplete=true;continue;}
    //$$             if(isLocationContainer(entity))
    //$$                 sources.add(new Source(new MaterialSupplyScan.Position(pos.getX(),pos.getY(),pos.getZ()),entity));
    //$$         }
    //$$     }
    //$$     Status status=next>=total?Status.COMPLETE:Status.BUDGET_EXHAUSTED;
    //$$     return new Result(status,sources,visited,next,incomplete);
    //$$ }
    //#else
    public static Result discoverNearby(ServerLevel level,double centerX,double centerY,double centerZ,long cursor){
        requireServerThread(level);
        return new Result(Status.UNSUPPORTED_DIMENSION,Collections.emptyList(),0,0L,true);
    }
    //#endif

    //#if MC >= 12111
    //$$ private static List<MaterialSupplyScan.Position> indexedPositions(ServerLevel level,int cx,int cz){
    //$$     LevelChunk chunk=level.getChunkSource().getChunkNow(cx,cz);
    //$$     if(chunk==null)return Collections.emptyList();
    //$$     // Dense chunks fall back before sorting/copying a large live collection.
    //$$     if(chunk.getBlockEntities().size()>512)return null;
    //$$     // Include pending serialized block entities, not just already promoted ones.
    //$$     java.util.Set<BlockPos> positions=chunk.getBlockEntitiesPos();
    //$$     if(positions.size()>512)return null;
    //$$     List<MaterialSupplyScan.Position> result=new ArrayList<>(positions.size());
    //$$     for(BlockPos pos:positions)
    //$$         result.add(new MaterialSupplyScan.Position(pos.getX(),pos.getY(),pos.getZ()));
    //$$     return result;
    //$$ }
    //#endif

    /** Nearby location search is limited to the supported chest, barrel and shulker shapes. */
    static boolean isLocationContainer(BlockEntity entity){
        return isOrdinaryStorage(entity);
    }

    /** Each double-chest half is a distinct physical block entity. */
    static boolean isOrdinaryStorage(BlockEntity entity){
        return entity instanceof Container
                &&(entity instanceof ChestBlockEntity||entity instanceof BarrelBlockEntity||entity instanceof ShulkerBoxBlockEntity);
    }

    private static void requireServerThread(ServerLevel level){
        if(level==null||level.getServer()==null||!level.getServer().isSameThread())
            throw new IllegalStateException("Material scan requires the server main thread");
    }

    public static String dimensionId(ServerLevel level){
        // The source-build node targets 1.15.2: unsupported dimensions must fail closed.
        // 主源码按 1.15.2 编译；未核实的旧版维度 API 必须安全拒绝。
        //#if MC >= 12111
        //$$ return level.dimension().identifier().toString();
        //#elseif MC >= 11600
        //$$ return level.dimension().location().toString();
        //#else
        return null;
        //#endif
    }
}
