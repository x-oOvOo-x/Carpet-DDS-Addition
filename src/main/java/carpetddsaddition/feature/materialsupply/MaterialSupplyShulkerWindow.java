package carpetddsaddition.feature.materialsupply;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.IntPredicate;

/** Bounded physical host slots, independent of mutable box contents. */
public final class MaterialSupplyShulkerWindow {
    public final List<Integer> slots;
    public final int nextSlot;

    private MaterialSupplyShulkerWindow(List<Integer> slots,int nextSlot){
        this.slots=Collections.unmodifiableList(slots);
        this.nextSlot=nextSlot;
    }

    public static MaterialSupplyShulkerWindow scan(int size,int start,int limit,IntPredicate isBox){
        if(size<0||size>128||start<0||limit<=0||isBox==null)
            throw new IllegalArgumentException("Invalid shulker scan window");
        List<Integer> slots=new ArrayList<>();
        for(int slot=Math.min(start,size);slot<size;slot++){
            if(!isBox.test(slot))continue;
            if(slots.size()==limit)return new MaterialSupplyShulkerWindow(slots,slot);
            slots.add(slot);
        }
        return new MaterialSupplyShulkerWindow(slots,-1);
    }
}
