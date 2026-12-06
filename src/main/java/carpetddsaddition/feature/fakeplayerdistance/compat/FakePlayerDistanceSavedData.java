/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 *
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.fakeplayerdistance.compat;

import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceProfile;
import carpetddsaddition.feature.fakeplayerdistance.FakePlayerDistanceStore;
import net.minecraft.server.MinecraftServer;
//#if MC >= 11601 && MC < 11904
//$$ import net.minecraft.world.level.storage.LevelResource;
//#endif
//#if MC < 11601
import net.minecraft.world.level.dimension.DimensionType;
//#endif
//#if MC < 11904
import java.nio.file.Path;
//#endif

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

//#if MC >= 11904
//$$ import net.minecraft.nbt.CompoundTag;
//$$ import net.minecraft.nbt.ListTag;
//$$ import net.minecraft.nbt.Tag;
//$$ import net.minecraft.server.level.ServerLevel;
//$$ import net.minecraft.world.level.saveddata.SavedData;
//#endif
//#if MC >= 11904 && MC < 12105
//$$ import net.minecraft.nbt.NumericTag;
//$$ import net.minecraft.nbt.StringTag;
//#endif
//#if MC >= 12005 && MC < 12105
//$$ import net.minecraft.core.HolderLookup;
//#endif
//#if MC >= 12002
//$$ import net.minecraft.util.datafix.DataFixTypes;
//#endif
//#if MC >= 12105
//$$ import com.mojang.serialization.Codec;
//$$ import net.minecraft.world.level.saveddata.SavedDataType;
//#endif
//#if MC >= 260102
//$$ import net.minecraft.resources.Identifier;
//#endif

/**
 * Minecraft-version boundary for UUID profile SavedData.
 *
 * <p>1.19.4+ uses Vanilla SavedData. Older versions use a bounded,
 * atomic world-local file. Versions 1.14.4 and 1.15.2 resolve their
 * world directory via Overworld LevelStorage; 1.16.5–1.18.2 use
 * LevelResource.ROOT. Records are loaded before fake contribution hooks.
 * </p>
 */
//#if MC >= 11904
//$$ public final class FakePlayerDistanceSavedData extends SavedData {
//#else
public final class FakePlayerDistanceSavedData {
//#endif
    private FakePlayerDistanceSavedData() {}

    //#if MC < 11904
    private static final String LEGACY_FILE = "carpet-dds-addition-fake-player-distance.properties";
    private static MinecraftServer legacyBoundServer;
    private static Path legacyPath;
    //#if MC >= 11802
    //$$ private static final boolean LEGACY_SIMULATION = true;
    //#else
    private static final boolean LEGACY_SIMULATION = false;
    //#endif
    //#endif

    //#if MC >= 11904
    //$$ private static final String DATA_NAME = "carpet_dds_addition_fake_player_distance";
    //$$ private static final int DATA_VERSION = 1;
    //$$ private static final String VERSION = "DataVersion", PROFILES = "Profiles", ID = "Id",
    //$$         NAME = "Name", LOADING = "Loading", SIMULATION = "Simulation";
    //$$ private static MinecraftServer boundServer;
    //$$ private static FakePlayerDistanceSavedData activeData;
    //#endif

    //#if MC >= 12105
    //$$ private static final Codec<FakePlayerDistanceSavedData> CODEC = CompoundTag.CODEC.xmap(
    //$$         FakePlayerDistanceSavedData::decode, FakePlayerDistanceSavedData::encode);
    //$$ private static final SavedDataType<FakePlayerDistanceSavedData> TYPE = new SavedDataType<>(
    //#if MC >= 260102
    //$$         Identifier.withDefaultNamespace(DATA_NAME),
    //#else
    //$$         DATA_NAME,
    //#endif
    //$$         FakePlayerDistanceSavedData::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    //#endif

    public static void ensureLoaded(MinecraftServer server) {
        //#if MC < 11904
        if (legacyBoundServer != server) {
        //#if MC < 11601
            if (server.getLevel(DimensionType.OVERWORLD) == null) return;
        //#else
        //$$ if (server.overworld() == null) return;
        //#endif
        //#if MC >= 11601
        //$$     Path worldPath = server.getWorldPath(LevelResource.ROOT).resolve("data").resolve(LEGACY_FILE);
        //#else
            Path worldPath = server.getLevel(DimensionType.OVERWORLD).getLevelStorage()
                    .getFolder().toPath().resolve("data").resolve(LEGACY_FILE);
        //#endif
            FakePlayerDistanceStore.replaceFromLoad(
                    FakePlayerDistanceLegacyFile.load(worldPath, LEGACY_SIMULATION));
            legacyPath = worldPath;
            legacyBoundServer = server;
        }
        //#endif
        //#if MC >= 11904
        //$$ if (boundServer == server && activeData != null) return;
        //$$ ServerLevel overworld = server.overworld();
        //$$ if (overworld == null) return; // Carpet may call onServerLoaded before worlds exist.
        //$$ boundServer = server;
        //$$ activeData = null;
        //$$ FakePlayerDistanceStore.clearForWorldChange();
        //#endif
        //#if MC >= 12105
        //$$ activeData = overworld.getDataStorage().computeIfAbsent(TYPE);
        //#elseif MC >= 12002
        //$$ activeData = overworld.getDataStorage().computeIfAbsent(factory(), DATA_NAME);
        //#elseif MC >= 11904
        //$$ activeData = overworld.getDataStorage().computeIfAbsent(
        //$$         FakePlayerDistanceSavedData::loadLegacy, FakePlayerDistanceSavedData::new, DATA_NAME);
        //#endif
    }

    public static void markDirty() {
        //#if MC < 11904
        if (legacyPath != null) FakePlayerDistanceLegacyFile.save(
                legacyPath, FakePlayerDistanceStore.snapshot(), LEGACY_SIMULATION);
        //#endif
        //#if MC >= 11904
        //$$ if (activeData != null) activeData.setDirty();
        //#endif
    }

    public static void resetRuntimeState() {
        //#if MC < 11904
        legacyBoundServer = null;
        legacyPath = null;
        //#endif
        //#if MC >= 11904
        //$$ boundServer = null;
        //$$ activeData = null;
        //#endif
    }

    //#if MC >= 12105
    //$$ private static FakePlayerDistanceSavedData decode(CompoundTag tag) {
    //$$     FakePlayerDistanceSavedData data = new FakePlayerDistanceSavedData();
    //$$     readIntoStore(tag);
    //$$     return data;
    //$$ }
    //$$ private static CompoundTag encode(FakePlayerDistanceSavedData data) { return createSaveTag(); }
    //#endif

    //#if MC >= 12005 && MC < 12105
    //$$ private static SavedData.Factory<FakePlayerDistanceSavedData> factory() {
    //$$     return new SavedData.Factory<>(FakePlayerDistanceSavedData::new,
    //$$             FakePlayerDistanceSavedData::loadWithRegistries, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    //$$ }
    //$$ private static FakePlayerDistanceSavedData loadWithRegistries(CompoundTag tag, HolderLookup.Provider registries) {
    //$$     return readLegacy(tag);
    //$$ }
    //$$ @Override public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
    //$$     writeToTag(tag);
    //$$     return tag;
    //$$ }
    //#endif

    //#if MC >= 12002 && MC < 12005
    //$$ private static SavedData.Factory<FakePlayerDistanceSavedData> factory() {
    //$$     return new SavedData.Factory<>(FakePlayerDistanceSavedData::new,
    //$$             FakePlayerDistanceSavedData::readLegacy, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    //$$ }
    //#endif

    //#if MC >= 11904 && MC < 12002
    //$$ private static FakePlayerDistanceSavedData loadLegacy(CompoundTag tag) { return readLegacy(tag); }
    //#endif

    //#if MC >= 11904 && MC < 12105
    //$$ private static FakePlayerDistanceSavedData readLegacy(CompoundTag tag) {
    //$$     FakePlayerDistanceSavedData data = new FakePlayerDistanceSavedData();
    //$$     readIntoStore(tag);
    //$$     return data;
    //$$ }
    //#endif

    //#if MC >= 11904 && MC < 12005
    //$$ @Override public CompoundTag save(CompoundTag tag) {
    //$$     writeToTag(tag);
    //$$     return tag;
    //$$ }
    //#endif

    //#if MC >= 11904
    //$$ private static CompoundTag createSaveTag() {
    //$$     CompoundTag root = new CompoundTag();
    //$$     writeToTag(root);
    //$$     return root;
    //$$ }
    //$$ private static void writeToTag(CompoundTag root) {
    //$$     root.putInt(VERSION, DATA_VERSION);
    //$$     ListTag entries = new ListTag();
    //$$     for (Map.Entry<UUID, FakePlayerDistanceStore.Entry> record : FakePlayerDistanceStore.snapshot().entrySet()) {
    //$$         CompoundTag entry = new CompoundTag();
    //$$         FakePlayerDistanceProfile profile = record.getValue().profile();
    //$$         entry.putString(ID, record.getKey().toString());
    //$$         entry.putInt(LOADING, profile.loadingDistance());
    //$$         entry.putInt(SIMULATION, profile.simulationDistance());
    //$$         entry.putString(NAME, record.getValue().lastKnownName());
    //$$         entries.add(entry);
    //$$     }
    //$$     root.put(PROFILES, entries);
    //$$ }
    //$$ private static void readIntoStore(CompoundTag root) {
    //$$     Integer version = readInt(root, VERSION);
    //$$     if (version == null || version.intValue() != DATA_VERSION) {
    //$$         System.err.println("[CDA FakePlayerDistance] Ignored unknown SavedData schema");
    //$$         FakePlayerDistanceStore.clearForWorldChange();
    //$$         return;
    //$$     }
    //$$     Map<UUID, FakePlayerDistanceStore.Entry> loaded = new LinkedHashMap<>();
    //$$     Tag raw = root.get(PROFILES);
    //$$     if (raw instanceof ListTag) {
    //$$         ListTag entries = (ListTag) raw;
    //$$         for (int i = 0; i < entries.size(); i++) {
    //$$             Tag rawEntry = entries.get(i);
    //$$             if (!(rawEntry instanceof CompoundTag)) continue;
    //$$             CompoundTag entry = (CompoundTag) rawEntry;
    //$$             String id = readString(entry, ID);
    //$$             if (id == null) continue;
    //$$             try {
    //$$                 UUID uuid = UUID.fromString(id);
    //$$                 int loading = validatedDistance(entry, LOADING, uuid);
    //$$                 int simulation = validatedDistance(entry, SIMULATION, uuid);
    //$$                 FakePlayerDistanceProfile profile = new FakePlayerDistanceProfile(loading, simulation);
    //$$                 if (!profile.isInherited()) loaded.put(uuid, new FakePlayerDistanceStore.Entry(profile, readString(entry, NAME)));
    //$$             } catch (IllegalArgumentException invalid) {
    //$$                 System.err.println("[CDA FakePlayerDistance] Ignored invalid profile UUID: " + id);
    //$$             }
    //$$         }
    //$$     }
    //$$     FakePlayerDistanceStore.replaceFromLoad(loaded);
    //$$ }
    //$$ private static int validatedDistance(CompoundTag entry, String key, UUID uuid) {
    //$$     Integer value = readInt(entry, key);
    //$$     if (value == null) return FakePlayerDistanceProfile.INHERIT;
    //$$     int distance = value.intValue();
    //$$     if (distance == FakePlayerDistanceProfile.INHERIT ||
    //$$             (distance >= FakePlayerDistanceProfile.MIN_DISTANCE && distance <= FakePlayerDistanceProfile.MAX_DISTANCE))
    //$$         return distance;
    //$$     System.err.println("[CDA FakePlayerDistance] Invalid " + key + " for " + uuid + "; falling back to INHERIT");
    //$$     return FakePlayerDistanceProfile.INHERIT;
    //$$ }
    //#endif

    //#if MC >= 12105
    //$$ private static Integer readInt(CompoundTag tag, String key) { return tag.getInt(key).orElse(null); }
    //$$ private static String readString(CompoundTag tag, String key) { return tag.getString(key).orElse(null); }
    //#elseif MC >= 11904
    //$$ private static Integer readInt(CompoundTag tag, String key) {
    //$$     Tag value = tag.get(key);
    //$$     return value instanceof NumericTag ? Integer.valueOf(((NumericTag) value).getAsInt()) : null;
    //$$ }
    //$$ private static String readString(CompoundTag tag, String key) {
    //$$     Tag value = tag.get(key);
    //$$     return value instanceof StringTag ? ((StringTag) value).getAsString() : null;
    //$$ }
    //#endif
}
