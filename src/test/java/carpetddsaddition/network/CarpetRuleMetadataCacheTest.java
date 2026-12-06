package carpetddsaddition.network;

import org.junit.jupiter.api.Test;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

final class CarpetRuleMetadataCacheTest {
    @Test void staticMetadataIsSharedByRuleIdentityAndClearedAtLifecycleBoundary() {
        CarpetRuleMetadataSync.resetCaches();
        try {
            Object rule = new Object();
            AtomicInteger loads = new AtomicInteger();
            CarpetRuleMetadataSync.StaticRuleMetadata first =
                    CarpetRuleMetadataSync.cachedRuleMetadata(rule, () -> {
                        loads.incrementAndGet();
                        return metadata("false");
                    });
            CarpetRuleMetadataSync.StaticRuleMetadata second =
                    CarpetRuleMetadataSync.cachedRuleMetadata(rule, () -> {
                        loads.incrementAndGet();
                        return metadata("true");
                    });

            assertSame(first, second);
            assertEquals("cachedRule", second.name);
            assertEquals("false", second.defaultValue);
            assertEquals(1, loads.get());

            CarpetRuleMetadataSync.resetCaches();
            CarpetRuleMetadataSync.StaticRuleMetadata afterReset =
                    CarpetRuleMetadataSync.cachedRuleMetadata(rule, () -> {
                        loads.incrementAndGet();
                        return metadata("true");
                    });
            assertNotSame(first, afterReset);
            assertEquals("true", afterReset.defaultValue);
            assertEquals(2, loads.get());
        } finally {
            CarpetRuleMetadataSync.resetCaches();
        }
    }

    @Test void lifecycleCallbacksClearServerBoundMetadata() {
        Object rule = new Object();
        CarpetRuleMetadataSync.resetCaches();
        CarpetRuleMetadataSync.StaticRuleMetadata first =
                CarpetRuleMetadataSync.cachedRuleMetadata(rule, () -> metadata("false"));

        CarpetRuleMetadataSyncLifecycle.INSTANCE.onServerLoaded(null);
        CarpetRuleMetadataSync.StaticRuleMetadata afterLoad =
                CarpetRuleMetadataSync.cachedRuleMetadata(rule, () -> metadata("true"));
        assertNotSame(first, afterLoad);

        CarpetRuleMetadataSyncLifecycle.INSTANCE.onReload(null);
        CarpetRuleMetadataSync.StaticRuleMetadata afterReload =
                CarpetRuleMetadataSync.cachedRuleMetadata(rule, () -> metadata("false"));
        assertNotSame(afterLoad, afterReload);

        CarpetRuleMetadataSyncLifecycle.INSTANCE.onServerClosed(null);
        CarpetRuleMetadataSync.StaticRuleMetadata afterClose =
                CarpetRuleMetadataSync.cachedRuleMetadata(rule, () -> metadata("true"));
        assertNotSame(afterReload, afterClose);
        CarpetRuleMetadataSync.resetCaches();
    }

    @Test void cachedServerBindingDoesNotStronglyRetainClosedServer() throws Exception {
        Field field = CarpetRuleMetadataSync.class.getDeclaredField("cachedServer");
        assertTrue(WeakReference.class.isAssignableFrom(field.getType()));
    }

    @Test void staticMetadataIsSharedAcrossMultiplePlayerCollectionsForHundredsOfRules()
            throws Exception {
        CarpetRuleMetadataSync.resetCaches();
        try {
            List<CacheTestRule> rules = new ArrayList<>();
            for (int i = 0; i < 300; i++) rules.add(new CacheTestRule("rule" + i));

            CacheTestManager manager = new CacheTestManager(rules);
            List<CarpetRuleMetadataSync.Record> firstPlayer = collect(manager);
            assertEquals(300, firstPlayer.size());

            for (CacheTestRule rule : rules) rule.setValue("updated");
            List<CarpetRuleMetadataSync.Record> secondPlayer = collect(manager);

            assertEquals(300, secondPlayer.size());
            for (int i = 0; i < rules.size(); i++) {
                CacheTestRule rule = rules.get(i);
                assertEquals(1, rule.defaultReads.get());
                assertEquals(1, rule.suggestionReads.get());
                assertEquals(1, rule.categoryReads.get());
                assertEquals(2, rule.valueReads.get());
                assertEquals("updated", secondPlayer.get(i).value);
            }
        } finally {
            CarpetRuleMetadataSync.resetCaches();
        }
    }

    private static List<CarpetRuleMetadataSync.Record> collect(CacheTestManager manager)
            throws ReflectiveOperationException {
        Method method = CarpetRuleMetadataSync.class.getDeclaredMethod(
                "collectManager", Object.class, net.minecraft.server.MinecraftServer.class,
                List.class, boolean.class);
        method.setAccessible(true);
        List<CarpetRuleMetadataSync.Record> records = new ArrayList<>();
        method.invoke(null, manager, null, records, false);
        return records;
    }

    public static final class CacheTestManager {
        private final Collection<CacheTestRule> rules;

        CacheTestManager(Collection<CacheTestRule> rules) {
            this.rules = rules;
        }

        public String getIdentifier() {
            return "cache-test";
        }

        public Collection<CacheTestRule> getRules() {
            return rules;
        }
    }

    public static final class CacheTestRule {
        private final String name;
        private String value = "initial";
        final AtomicInteger valueReads = new AtomicInteger();
        final AtomicInteger defaultReads = new AtomicInteger();
        final AtomicInteger suggestionReads = new AtomicInteger();
        final AtomicInteger categoryReads = new AtomicInteger();

        CacheTestRule(String name) {
            this.name = name;
        }

        void setValue(String value) {
            this.value = value;
        }

        public String getName() {
            return name;
        }

        public String getAsString() {
            valueReads.incrementAndGet();
            return value;
        }

        public String getDefaultValue() {
            defaultReads.incrementAndGet();
            return "default";
        }

        public Collection<String> getSuggestions() {
            suggestionReads.incrementAndGet();
            return Arrays.asList("first", "second");
        }

        public Collection<String> getCategories() {
            categoryReads.incrementAndGet();
            return Collections.singletonList("feature");
        }
    }

    @Test void verifiedUnknownOwnerIsCachedAsUnknown() {
        CarpetRuleMetadataSync.resetCaches();
        try {
            AtomicInteger resolutions = new AtomicInteger();
            assertNull(CarpetRuleMetadataSync.cachedOwner(getClass(), type -> {
                resolutions.incrementAndGet();
                return null;
            }));
            assertNull(CarpetRuleMetadataSync.cachedOwner(getClass(), type -> {
                resolutions.incrementAndGet();
                return "must-not-replace-unknown";
            }));
            assertEquals(1, resolutions.get());
        } finally {
            CarpetRuleMetadataSync.resetCaches();
        }
    }

    @Test void configCacheRefreshesWhenFileStampChangesEvenAtSameSize() throws Exception {
        CarpetRuleMetadataSync.resetCaches();
        Path directory = Files.createTempDirectory("cda-rule-metadata-cache");
        Path config = directory.resolve("carpet.conf");
        try {
            Files.write(config, Collections.singletonList("alpha true"));
            Set<String> first = CarpetRuleMetadataSync.readConfigFile(config);
            assertEquals(Collections.singleton("alpha"), first);
            assertSame(first, CarpetRuleMetadataSync.readConfigFile(config));

            FileTime previous = Files.getLastModifiedTime(config);
            Files.write(config, Collections.singletonList("bravo true"));
            Files.setLastModifiedTime(config, FileTime.fromMillis(previous.toMillis() + 10_000));

            Set<String> second = CarpetRuleMetadataSync.readConfigFile(config);
            assertEquals(Collections.singleton("bravo"), second);
            assertNotSame(first, second);
            assertThrows(UnsupportedOperationException.class, () -> second.add("other"));
        } finally {
            CarpetRuleMetadataSync.resetCaches();
            Files.deleteIfExists(config);
            Files.deleteIfExists(directory);
        }
    }

    @Test void persistenceStateKeepsUnknownDistinctFromAbsent() {
        assertEquals(0, CarpetRuleMetadataSync.persistenceState(null, "someRule"));
        assertEquals(2, CarpetRuleMetadataSync.persistenceState(Collections.emptySet(), "someRule"));
        assertEquals(1, CarpetRuleMetadataSync.persistenceState(
                Collections.singleton("someRule"), "someRule"));
    }

    private static CarpetRuleMetadataSync.StaticRuleMetadata metadata(String defaultValue) {
        return new CarpetRuleMetadataSync.StaticRuleMetadata("cachedRule",defaultValue,
                null,null,Collections.emptyList(),Arrays.asList("feature"));
    }
}
