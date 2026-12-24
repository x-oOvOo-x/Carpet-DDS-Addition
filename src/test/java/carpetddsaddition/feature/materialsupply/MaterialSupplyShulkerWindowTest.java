package carpetddsaddition.feature.materialsupply;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

final class MaterialSupplyShulkerWindowTest {
    @Test void everyHostSlotIsReachableWithEightPerProbe(){
        List<Integer> seen=new ArrayList<>();
        int cursor=0;
        while(cursor>=0){
            MaterialSupplyShulkerWindow w=MaterialSupplyShulkerWindow.scan(54,cursor,8,slot->slot%2==0);
            assertTrue(w.slots.size()<=8);
            seen.addAll(w.slots);
            if(w.nextSlot>=0)assertTrue(w.nextSlot>cursor);
            cursor=w.nextSlot;
        }
        assertEquals(27,seen.size());
        for(int i=0;i<27;i++)assertEquals(i*2,seen.get(i).intValue());
    }

    @Test void exactBudgetEndsWithoutAnExtraContinuation(){
        MaterialSupplyShulkerWindow w=MaterialSupplyShulkerWindow.scan(27,0,8,slot->slot<8);
        assertEquals(8,w.slots.size());
        assertEquals(-1,w.nextSlot);
    }

    @Test void ninthBoxAndLastSlotAreNotSkipped(){
        MaterialSupplyShulkerWindow first=MaterialSupplyShulkerWindow.scan(27,0,8,slot->slot<9||slot==26);
        assertEquals(8,first.nextSlot);
        MaterialSupplyShulkerWindow second=MaterialSupplyShulkerWindow.scan(27,first.nextSlot,8,slot->slot<9||slot==26);
        assertEquals(java.util.Arrays.asList(8,26),second.slots);
        assertEquals(-1,second.nextSlot);
        assertEquals(-1,MaterialSupplyShulkerWindow.scan(5,26,8,slot->true).nextSlot);
    }
}
