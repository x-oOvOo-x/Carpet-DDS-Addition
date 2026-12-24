package carpetddsaddition.feature.bettertotemofundying.compat;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BetterTotemMessagesTest {
    @Test
    void warningThresholds() {
        String prefix = "carpetddsaddition.bettertotemofundying.reserve.";
        assertEquals(prefix + "empty", BetterTotemMessages.warningKey(0));
        assertEquals(prefix + "last", BetterTotemMessages.warningKey(1));
        assertEquals(prefix + "low", BetterTotemMessages.warningKey(2));
        assertEquals(prefix + "low", BetterTotemMessages.warningKey(3));
        assertNull(BetterTotemMessages.warningKey(4));
        assertNull(BetterTotemMessages.warningKey(27));
    }
}
