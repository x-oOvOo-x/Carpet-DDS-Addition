package carpetddsaddition.feature.fakeplayerdistance;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceServerStateTest {
    private static final UUID ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Test void verifiedServerAndTransportRetainIndependentCaps() {
        var caps = FakePlayerDistanceCapabilities.forMinecraft(260200);
        var state = FakePlayerDistanceServerState.snapshot(ID,
                new FakePlayerDistanceProfile(16, 10), caps, true, true, 12, 5);
        assertEquals(ID, state.targetUuid());
        assertEquals(16, state.resolved().loadingConfigured());
        assertEquals(12, state.resolved().loadingEffective());
        assertEquals(10, state.resolved().simulationConfigured());
        assertEquals(5, state.resolved().simulationEffective());
        assertTrue(state.serverEditable());
        assertTrue(caps.editorAvailable());
    }

    @Test void nominalLoadingPreviewUsesNativeBaselineOnlyWhenInherited() {
        var caps = FakePlayerDistanceCapabilities.forMinecraft(12111);
        var inherited = FakePlayerDistanceServerState.snapshot(ID,
                FakePlayerDistanceProfile.inherited(), caps, true, true, 64, 12, 12);
        assertEquals(64, inherited.resolved().loadingEffective());
        assertEquals(12, inherited.loadingPreview());
        var explicit = FakePlayerDistanceServerState.snapshot(ID,
                new FakePlayerDistanceProfile(32, 0), caps, true, true, 64, 12, 12);
        assertEquals(32, explicit.loadingPreview());
        var unavailable = FakePlayerDistanceServerState.snapshot(ID,
                FakePlayerDistanceProfile.inherited(), caps, true, true, 64, 12, -1);
        assertEquals(64, unavailable.loadingPreview());
    }

    @Test void ruleOffRetainsSavedButRevertsEffectiveContributions() {
        var caps = FakePlayerDistanceCapabilities.forMinecraft(260200);
        var state = FakePlayerDistanceServerState.snapshot(ID,
                new FakePlayerDistanceProfile(2, 2), caps, false, true, 12, 5);
        assertEquals(2, state.resolved().loadingConfigured());
        assertEquals(12, state.resolved().loadingEffective());
        assertEquals(5, state.resolved().simulationEffective());
        assertFalse(state.serverEditable());
    }

    @Test void verifiedScopedServerRuntimeHasOptionalClientProtocol() {
        for (int mc : new int[]{12111, 260102, 260200, 260300, 260400, 260401}) {
            var caps = FakePlayerDistanceCapabilities.forMinecraft(mc);
            var state = FakePlayerDistanceServerState.snapshot(
                    ID, FakePlayerDistanceProfile.inherited(), caps, true, true, 12, 5);
            assertTrue(state.serverEditable(), "native server control passed runtime acceptance " + mc);
            assertTrue(caps.clientProtocolImplemented());
            assertTrue(caps.editorAvailable());
        }
    }

    @Test void accepted2641KeepsRuleAndFakeIdentityGates() {
        var caps = FakePlayerDistanceCapabilities.forMinecraft(260401);
        assertTrue(caps.nativeRuntimeVerified());
        assertTrue(caps.editorAvailable());
        assertTrue(FakePlayerDistanceServerState.snapshot(ID, FakePlayerDistanceProfile.inherited(), caps, true, true, 12, 5).serverEditable());
        assertFalse(FakePlayerDistanceServerState.snapshot(ID, FakePlayerDistanceProfile.inherited(), caps, false, true, 12, 5).serverEditable());
        assertFalse(FakePlayerDistanceServerState.snapshot(ID, FakePlayerDistanceProfile.inherited(), caps, true, false, 12, 5).serverEditable());
    }

    @Test void otherUnverifiedVersionsCannotAdvertiseEditableRuntime() {
        for (int mc : new int[] {11404, 11802, 12105, 12108, 12109, 12110}) {
            var caps = FakePlayerDistanceCapabilities.forMinecraft(mc);
            var state = FakePlayerDistanceServerState.snapshot(
                    ID, FakePlayerDistanceProfile.inherited(), caps, true, true, 12, 5);
            assertFalse(state.serverEditable(), "server runtime unverified " + mc);
            assertFalse(caps.editorAvailable(), "client never advertised " + mc);
        }
    }
}
