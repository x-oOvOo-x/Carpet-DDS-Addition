package carpetddsaddition.feature.fakeplayerdistance;

import carpetddsaddition.feature.fakeplayerdistance.compat.FakePlayerDistanceCompat;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

final class FakePlayerDistanceCapabilitiesTest {
    @Test void allActiveVersionGroupsAdvertiseOnlyImplementedCapabilities() {
        Map<Integer, boolean[]> expected = new LinkedHashMap<>();
        expected.put(11404, new boolean[]{false, false, false});
        expected.put(11502, new boolean[]{false, false, false});
        expected.put(11605, new boolean[]{false, false, false});
        expected.put(11701, new boolean[]{false, false, false});
        expected.put(11802, new boolean[]{false, true, false});
        expected.put(11904, new boolean[]{false, true, false});
        expected.put(12001, new boolean[]{false, true, false});
        expected.put(12002, new boolean[]{false, true, false});
        expected.put(12004, new boolean[]{false, true, false});
        expected.put(12006, new boolean[]{false, true, false});
        expected.put(12101, new boolean[]{false, true, false});
        expected.put(12103, new boolean[]{false, true, false});
        expected.put(12104, new boolean[]{false, true, false});
        expected.put(12105, new boolean[]{false, true, false});
        expected.put(12108, new boolean[]{false, true, false});
        expected.put(12109, new boolean[]{false, true, false});
        expected.put(12110, new boolean[]{false, true, false});
        expected.put(12111, new boolean[]{true, true, true});
        expected.put(260102, new boolean[]{true, true, true});
        expected.put(260200, new boolean[]{true, true, true});
        expected.put(260300, new boolean[]{true, true, true});
        expected.put(260400, new boolean[]{true, true, true});
        expected.put(260401, new boolean[]{true, true, true});
        for (Map.Entry<Integer, boolean[]> entry : expected.entrySet()) {
            FakePlayerDistanceCapabilities caps = FakePlayerDistanceCapabilities.forMinecraft(entry.getKey());
            boolean[] flags = entry.getValue();
            assertEquals(flags[0], caps.persistentProfiles(), "persistence " + entry.getKey());
            assertEquals(flags[1], caps.simulationSettingExists(), "simulation setting " + entry.getKey());
            assertEquals(flags[2], caps.trackingHookAvailable(), "tracking " + entry.getKey());
            boolean verifiedNative = entry.getKey() == 12111 || entry.getKey() == 260102 || entry.getKey() == 260200 || entry.getKey() == 260300 || entry.getKey() == 260400 || entry.getKey() == 260401;
            assertEquals(verifiedNative, caps.nativeRuntimeVerified());
            assertEquals(verifiedNative, caps.loadingContributionImplemented(), "native loading " + entry.getKey());
            assertEquals(verifiedNative, caps.simulationContributionImplemented(), "native simulation " + entry.getKey());
            assertEquals(verifiedNative, caps.serverControlAvailable(), "server control " + entry.getKey());
            boolean protocolImplemented = entry.getKey() >= 12111 && entry.getKey() <= 260401;
            assertEquals(protocolImplemented, caps.clientProtocolImplemented(), "transport scope " + entry.getKey());
            assertEquals(verifiedNative && protocolImplemented, caps.editorAvailable(), "only implemented native control may expose editor");
            assertEquals(FakePlayerDistanceProfile.MIN_DISTANCE, caps.distanceMin());
            assertEquals(FakePlayerDistanceProfile.MAX_DISTANCE, caps.distanceMax());
        }
    }

    @Test void runtimeCapabilityKeepsNativeContributionSeparateFromClientEditor() {
        FakePlayerDistanceCapabilities caps = FakePlayerDistanceCompat.capabilities();
        assertEquals(caps.loadingContributionImplemented()
                        && (!caps.simulationSettingExists() || caps.simulationContributionImplemented()),
                caps.serverControlAvailable());
        assertEquals(FakePlayerDistanceCompat.supportedVersion(), caps.clientProtocolImplemented());
        assertEquals(caps.nativeRuntimeVerified() && caps.serverControlAvailable() && caps.clientProtocolImplemented(), caps.editorAvailable());
    }
}
