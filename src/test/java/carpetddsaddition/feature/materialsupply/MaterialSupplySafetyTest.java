package carpetddsaddition.feature.materialsupply;

import java.util.Arrays;
import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class MaterialSupplySafetyTest {
    private static String id(){return UUID.randomUUID().toString();}
    @Test void oversizedAndMalformedRegionsFailClosed(){
        assertThrows(IllegalArgumentException.class,()->new MaterialSupplyRegion(id(),"minecraft:overworld",
                Integer.MIN_VALUE,0,0,Integer.MAX_VALUE,0,0));
        assertThrows(IllegalArgumentException.class,()->new MaterialSupplyRegion(id(),"minecraft:overworld",
                0,0,0,127,127,127));
        assertThrows(IllegalArgumentException.class,()->new MaterialSupplyRegion(id(),"bad dimension",
                0,0,0,1,1,1));
    }
    @Test void regionLimitsMatchTheNewClientContract(){
        assertDoesNotThrow(()->new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,63,3,63));
        assertThrows(IllegalArgumentException.class,()->new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,64,0,0));
        assertThrows(IllegalArgumentException.class,()->new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,63,4,63));
    }
    @Test void onlyExplicitActiveGroupIsConsidered(){
        MaterialSupplyRegion a=new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,1,1,1);
        MaterialSupplyRegion b=new MaterialSupplyRegion(id(),"minecraft:the_nether",0,0,0,1,1,1);
        MaterialSupplySelection.Group group=new MaterialSupplySelection.Group(id(),Arrays.asList(a.id,b.id));
        MaterialSupplySelection selection=new MaterialSupplySelection(Arrays.asList(a,b),
                Collections.singletonList(group),group.id);
        assertEquals(1,selection.activeRegions("minecraft:overworld").size());
        assertEquals(Arrays.asList("minecraft:overworld","minecraft:the_nether"),
                selection.activeDimensions());
        assertTrue(selection.activeRegions("minecraft:the_end").isEmpty());
        assertThrows(IllegalArgumentException.class,()->new MaterialSupplySelection(Arrays.asList(a,b),
                Collections.singletonList(group),id()));
    }
    @Test void unloadedChunksAreNeverProbedAndOverlapsAreDeduplicated(){
        MaterialSupplyRegion a=new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,1,0,1);
        MaterialSupplyRegion b=new MaterialSupplyRegion(id(),"minecraft:overworld",1,0,1,2,0,2);
        AtomicInteger visits=new AtomicInteger();
        MaterialSupplyScan.Result result=MaterialSupplyScan.find(Arrays.asList(a,b),"minecraft:overworld",
                (chunkX,chunkZ)->false,(x,y,z)->{visits.incrementAndGet();return true;});
        assertEquals(MaterialSupplyScan.Status.COMPLETE,result.status);
        assertEquals(0,visits.get());
        assertEquals(7,result.positionsVisited);
        MaterialSupplyScan.Result loaded=MaterialSupplyScan.find(Arrays.asList(a,b),"minecraft:overworld",
                (chunkX,chunkZ)->true,(x,y,z)->true);
        assertEquals(7,loaded.containers.size());
    }
    @Test void scanCursorReachesContainersBeyondTheInitialFourThousandPositions(){
        // x=0..15, z=0..15, y=0..31: 8192 logical positions, two full windows.
        MaterialSupplyRegion region=new MaterialSupplyRegion(id(),"minecraft:overworld",
                0,0,0,15,31,15);
        long cursor=0;
        boolean found=false;
        int uniqueScanned=0;
        for(int attempt=0;attempt<128&&!found;attempt++){
            MaterialSupplyScan.Result result=MaterialSupplyScan.find(
                    Collections.singletonList(region),"minecraft:overworld",
                    (cx,cz)->true,(x,y,z)->x==15&&y==31&&z==15,cursor);
            assertTrue(result.positionsVisited<=MaterialSupplyScan.MAX_POSITIONS);
            assertTrue(result.nextCursor>=0&&result.nextCursor<8192);
            uniqueScanned+=result.positionsVisited;
            if(!result.containers.isEmpty())found=true;
            else {
                // A time-limited run that visits zero positions cannot advance.
                // Do not let a false COMPLETE be treated as a found container.
                assertEquals(MaterialSupplyScan.Status.BUDGET_EXHAUSTED,result.status);
                cursor=result.nextCursor;
            }
        }
        assertTrue(found,"Bounded continuation must eventually scan the far end of a region");
        assertTrue(uniqueScanned>=4096);
    }

    @Test void cursorNormalizesAndCompletesWithoutRescanningEarlierPositions(){
        MaterialSupplyRegion a=new MaterialSupplyRegion(id(),"minecraft:overworld",
                0,0,0,1,0,1);
        MaterialSupplyRegion b=new MaterialSupplyRegion(id(),"minecraft:overworld",
                1,0,1,2,0,2);
        MaterialSupplyScan.Result result=MaterialSupplyScan.find(Arrays.asList(a,b),
                "minecraft:overworld",(cx,cz)->true,(x,y,z)->true,9L);
        assertEquals(MaterialSupplyScan.Status.COMPLETE,result.status);
        assertEquals(6,result.containers.size());
        assertEquals(6,result.positionsVisited);
        assertEquals(0L,result.nextCursor);
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyScan.find(
                Arrays.asList(a,b),"minecraft:overworld",(cx,cz)->true,
                (x,y,z)->true,-1L));
    }

    @Test void coordinateFallbackTerminatesAfterOnePassAcrossMultipleBudgets(){
        MaterialSupplyRegion a=new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,15,31,15);
        MaterialSupplyRegion b=new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,15,31,15);
        AtomicInteger probes=new AtomicInteger();
        long cursor=0;
        boolean complete=false;
        for(int attempt=0;attempt<128&&!complete;attempt++){
            MaterialSupplyScan.Result result=MaterialSupplyScan.find(Arrays.asList(a,b),
                    "minecraft:overworld",(cx,cz)->true,(x,y,z)->{probes.incrementAndGet();return false;},cursor);
            complete=result.status==MaterialSupplyScan.Status.COMPLETE;
            if(!complete)assertTrue(result.nextCursor>=cursor);
            cursor=result.nextCursor;
        }
        assertTrue(complete,"A missing item must finish scanning even in a large overlapping selection");
        assertEquals(8192,probes.get());
        assertEquals(0L,cursor);
    }

    @Test void unloadedChunkNeverBecomesMaterialEvenAfterCursorAdvances(){
        MaterialSupplyRegion region=new MaterialSupplyRegion(id(),"minecraft:overworld",
                0,0,0,31,15,31);
        AtomicInteger checked=new AtomicInteger();
        long cursor=0;
        for(int attempt=0;attempt<64;attempt++){
            MaterialSupplyScan.Result result=MaterialSupplyScan.find(
                    Collections.singletonList(region),"minecraft:overworld",
                    (cx,cz)->cx==0,(x,y,z)->{
                        checked.incrementAndGet();
                        assertTrue(x<16);
                        return false;
                    },cursor);
            assertTrue(result.containers.isEmpty());
            assertTrue(result.positionsVisited<=MaterialSupplyScan.MAX_POSITIONS);
            cursor=result.nextCursor;
            if(result.status==MaterialSupplyScan.Status.COMPLETE)break;
        }
        assertTrue(checked.get()>0);
    }

    @Test void indexedSparseScanProbesOnlyCandidatesAndDeduplicatesOverlaps(){
        MaterialSupplyRegion a=new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,63,3,63);
        MaterialSupplyRegion b=new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,15,3,15);
        MaterialSupplyScan.Position wanted=new MaterialSupplyScan.Position(3,2,5);
        AtomicInteger probes=new AtomicInteger();
        long cursor=0;
        int found=0;
        boolean complete=false;
        for(int i=0;i<128&&!complete;i++){
            MaterialSupplyScan.Result r=MaterialSupplyScan.findIndexed(Arrays.asList(a,b),"minecraft:overworld",
                    (cx,cz)->cx==0&&cz==0?Arrays.asList(wanted,new MaterialSupplyScan.Position(3,9,5)):
                            Collections.emptyList(),
                    (x,y,z)->{probes.incrementAndGet();return true;},cursor);
            found+=r.containers.size();
            complete=r.status==MaterialSupplyScan.Status.COMPLETE;
            cursor=r.nextCursor;
        }
        assertTrue(complete);
        assertEquals(1,found);
        assertEquals(1,probes.get());
    }

    @Test void indexedDenseFallbackCompletesWithoutWrappingAndReachesFarEnd(){
        MaterialSupplyRegion a=new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,63,3,63);
        long cursor=0;
        int found=0;
        boolean complete=false;
        for(int i=0;i<256&&!complete;i++){
            MaterialSupplyScan.Result r=MaterialSupplyScan.findIndexed(Collections.singletonList(a),
                    "minecraft:overworld",(cx,cz)->null,(x,y,z)->x==63&&y==3&&z==63,cursor);
            found+=r.containers.size();
            assertTrue(r.positionsVisited<=MaterialSupplyScan.MAX_POSITIONS);
            complete=r.status==MaterialSupplyScan.Status.COMPLETE;
            if(!complete)assertTrue(r.nextCursor>=cursor);
            cursor=r.nextCursor;
        }
        assertTrue(complete);
        assertEquals(0,cursor);
        assertEquals(1,found);
    }

    @Test void indexedContainerLimitResumesAtStableCoordinates(){
        MaterialSupplyRegion a=new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,15,0,15);
        java.util.List<MaterialSupplyScan.Position> positions=new java.util.ArrayList<>();
        for(int z=0;z<16;z++)for(int x=0;x<16;x++)positions.add(new MaterialSupplyScan.Position(x,0,z));
        java.util.Set<MaterialSupplyScan.Position> seen=new java.util.HashSet<>();
        long cursor=0;
        boolean complete=false;
        for(int i=0;i<128&&!complete;i++){
            Collections.reverse(positions);
            MaterialSupplyScan.Result r=MaterialSupplyScan.findIndexed(Collections.singletonList(a),
                    "minecraft:overworld",(cx,cz)->positions,(x,y,z)->true,cursor);
            assertTrue(r.containers.size()<=MaterialSupplyScan.MAX_CONTAINERS);
            for(MaterialSupplyScan.Position p:r.containers)assertTrue(seen.add(p));
            complete=r.status==MaterialSupplyScan.Status.COMPLETE;
            cursor=r.nextCursor;
        }
        assertTrue(complete);
        assertEquals(256,seen.size());
    }

    @Test void finalIndexedCandidateDoesNotRestartAtZeroWhenBudgetIsFull(){
        MaterialSupplyRegion a=new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,15,0,7);
        java.util.List<MaterialSupplyScan.Position> positions=new java.util.ArrayList<>();
        for(int z=0;z<8;z++)for(int x=0;x<16;x++)positions.add(new MaterialSupplyScan.Position(x,0,z));
        positions.add(new MaterialSupplyScan.Position(0,1,0)); // outside the selection
        long cursor=0;
        int found=0;
        boolean complete=false;
        for(int i=0;i<128&&!complete;i++){
            MaterialSupplyScan.Result r=MaterialSupplyScan.findIndexed(Collections.singletonList(a),
                    "minecraft:overworld",(cx,cz)->positions,(x,y,z)->true,cursor);
            found+=r.containers.size();
            complete=r.status==MaterialSupplyScan.Status.COMPLETE;
            cursor=r.nextCursor;
            if(!complete)assertTrue(cursor<128);
        }
        assertTrue(complete);
        assertEquals(128,found);
    }

    @Test void singleSourcePlanConservesItemsAndRespectsCapacity(){
        MaterialSupplyTransfer.Plan plan=MaterialSupplyTransfer.plan(37,61,64,16);
        assertNotNull(plan);
        assertEquals(3,plan.moved);
        assertEquals(34,plan.sourceAfter);
        assertEquals(64,plan.targetAfter);
        assertEquals(plan.sourceBefore+plan.targetBefore,plan.sourceAfter+plan.targetAfter);
        MaterialSupplyTransfer.Plan small=MaterialSupplyTransfer.plan(2,0,64,64);
        assertNotNull(small);
        assertEquals(2,small.moved);
        assertEquals(0,small.sourceAfter);
        assertEquals(2,small.targetAfter);
    }

    @Test void invalidSingleSourcePlansFailClosed(){
        assertNull(MaterialSupplyTransfer.plan(0,0,64,1));
        assertNull(MaterialSupplyTransfer.plan(-1,0,64,1));
        assertNull(MaterialSupplyTransfer.plan(65,0,64,1));
        assertNull(MaterialSupplyTransfer.plan(1,-1,64,1));
        assertNull(MaterialSupplyTransfer.plan(1,64,64,1));
        assertNull(MaterialSupplyTransfer.plan(1,0,0,1));
        assertNull(MaterialSupplyTransfer.plan(1,0,65,1));
        assertNull(MaterialSupplyTransfer.plan(1,0,64,0));
        assertNull(MaterialSupplyTransfer.plan(1,0,64,65));
    }

    @Test void everyValidSingleSourcePlanConservesItems(){
        for(int capacity=1;capacity<=64;capacity++)
            for(int source=1;source<=capacity;source++)
                for(int target=0;target<capacity;target++){
                    MaterialSupplyTransfer.Plan p=MaterialSupplyTransfer.plan(source,target,capacity,64);
                    assertNotNull(p);
                    assertTrue(p.moved>0&&p.moved<=source);
                    assertTrue(p.targetAfter<=capacity&&p.sourceAfter>=0);
                    assertEquals(source+target,p.sourceAfter+p.targetAfter);
                }
    }

    @Test void aLargeQueryCannotExceedTheScanBudget(){
        MaterialSupplyRegion area=new MaterialSupplyRegion(id(),"minecraft:overworld",0,0,0,63,3,63);
        AtomicInteger probes=new AtomicInteger();
        MaterialSupplyScan.Result r=MaterialSupplyScan.find(Collections.singletonList(area),"minecraft:overworld",
                (cx,cz)->true,(x,y,z)->{probes.incrementAndGet();return false;});
        assertEquals(MaterialSupplyScan.Status.BUDGET_EXHAUSTED,r.status);
        assertTrue(probes.get()<=MaterialSupplyScan.MAX_POSITIONS);
    }
}
