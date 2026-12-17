package com.psi.wsaws.common.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.DimensionDataStorage;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WayshrineNetworkData extends SavedData {
    public record WayshrineEntry(String name, BlockPos pos) {}
    private final Map<UUID, WayshrineEntry> entries = new HashMap<>();

    //access
    public static WayshrineNetworkData get(ServerLevel world) {
        DimensionDataStorage dim = world.getDataStorage();
        return dim.computeIfAbsent(
                new SavedData.Factory<>(WayshrineNetworkData::create, WayshrineNetworkData::load),
                "WayshrineNetworkData");
    }

    public Map<UUID, WayshrineEntry> getEntries() {
        return Collections.unmodifiableMap(entries);
    }

    //mutation
    public void register(UUID uuid, WayshrineEntry entry) {
        entries.put(uuid, entry);
        setDirty();
    }

    public void unregister(UUID uuid) {
        if(entries.remove(uuid) != null) setDirty();
    }

    public void rename(UUID uuid, String newName) {
        WayshrineEntry e = entries.get(uuid);
        if (e == null) return;
        entries.put(uuid, new WayshrineEntry(newName, e.pos));
        setDirty();
    }

    //serialization
    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag listTag = new ListTag();
        for (var entry : entries.entrySet()) {
            CompoundTag t = new CompoundTag();
            t.putUUID("uuid", entry.getKey());
            t.putString("name", entry.getValue().name);
            t.putLong("pos", entry.getValue().pos().asLong());
            listTag.add(t);
        }
        tag.put("entries", listTag);
        return tag;
    }

    public static WayshrineNetworkData load(CompoundTag tag, HolderLookup.Provider registries) {
        WayshrineNetworkData data = WayshrineNetworkData.create();
        ListTag list = tag.getList("entries", ListTag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); ++i) {
            CompoundTag t = list.getCompound(i);
            data.entries.put(
                    t.getUUID("uuid"),
                    new WayshrineEntry(
                            t.getString("name"),
                            BlockPos.of(t.getLong("pos"))));
        }
        return data;
    }

    public static WayshrineNetworkData create() {
        return new WayshrineNetworkData();
    }
}
