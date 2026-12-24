package carpetddsaddition.feature.materialsupply;

import java.util.Collections;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure profile-wire validation; no real inventory grant or network side effects.
 * 验证活跃组编码的安全边界，不替代服务端权限与实机取材测试。
 */
final class MaterialSupplyProfileWireTest {
    private static String id(){return UUID.randomUUID().toString();}

    @Test void validActiveGroupRetainsOrderAndDimension(){
        String g=id(),a=id(),b=id();
        String encoded=a+",minecraft:overworld,-1,0,2,1,3,4;"
                +b+",minecraft:the_nether,5,-1,7,6,2,8";
        MaterialSupplyProfileWire.Snapshot result=MaterialSupplyProfileWire.decode(1,g,encoded);
        assertEquals(2,result.regionCount);
        assertEquals(g,result.activeGroupId);
        assertEquals(a,result.selection.activeRegions("minecraft:overworld").get(0).id);
        assertEquals(b,result.selection.activeRegions("minecraft:the_nether").get(0).id);
        assertEquals(0,result.selection.activeRegions("minecraft:the_end").size());
    }

    @Test void legacyAndConsentCapableFormatsShareExactGeometry() {
        String g=id(),a=id(),wire=a+",minecraft:overworld,1,2,3,4,5,6";
        assertEquals(MaterialSupplyProfileWire.decode(1,g,wire).regionCount,
                MaterialSupplyProfileWire.decode(2,g,wire).regionCount);
        assertEquals(a,MaterialSupplyProfileWire.decode(2,g,wire)
                .selection.activeRegions("minecraft:overworld").get(0).id);
    }

    @Test void emptyActiveGroupIsNotAllSavedAreas(){
        MaterialSupplyProfileWire.Snapshot none=MaterialSupplyProfileWire.decode(1,"","");
        assertEquals(0,none.regionCount);
        assertNull(none.activeGroupId);
        assertEquals(Collections.emptyList(),none.selection.activeRegions("minecraft:overworld"));
        MaterialSupplyProfileWire.Snapshot empty=MaterialSupplyProfileWire.decode(1,id(),"");
        assertEquals(0,empty.regionCount);
    }

    @Test void rejectsInvalidWireAndExcessiveGeometry(){
        String g=id(),a=id();
        String valid=a+",minecraft:overworld,0,0,0,1,1,1";
        assertEquals(1,MaterialSupplyProfileWire.decode(2,g,valid).regionCount);
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(3,g,valid));
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(1,"",valid));
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(1,"not-a-uuid",valid));
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(1,g,valid+";"+valid));
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(1,g,valid+";"));
        assertEquals(1,MaterialSupplyProfileWire.decode(2,g,a+",minecraft:overworld,0,0,0,63,3,63").regionCount);
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(2,g,a+",minecraft:overworld,0,0,0,64,0,0"));
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(2,g,a+",minecraft:overworld,0,0,0,63,4,63"));
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(1,g,
                a+",minecraft:overworld,0,0,0,127,127,127"));
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(1,g,
                a+",minecraft:overworld,-2147483648,0,0,2147483647,0,0"));
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(1,g,
                a+",minecraft:overworld,0,0,0,1,1,NaN"));
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(1,g,
                String.join("",Collections.nCopies(MaterialSupplyProfileWire.MAX_ENCODED+1,"x"))));
        String many=String.join(";",Collections.nCopies(33,valid));
        assertThrows(IllegalArgumentException.class,()->MaterialSupplyProfileWire.decode(1,g,many));
    }
}
