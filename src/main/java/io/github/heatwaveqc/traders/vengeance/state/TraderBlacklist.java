package io.github.heatwaveqc.traders.vengeance.state;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** World-global vendettas and service progress. Stored in the Overworld's saved data. */
public final class TraderBlacklist extends SavedData {
    private static final String NAME = "traders_vengeance_offenders";
    private static final SavedData.Factory<TraderBlacklist> FACTORY =
        new SavedData.Factory<>(TraderBlacklist::new, TraderBlacklist::load, null);
    public static final int SERVICE_GOAL = 500;
    private final Map<UUID, Integer> offenders = new HashMap<>();

    public static TraderBlacklist get(ServerLevel anywhere) {
        return anywhere.getServer().overworld().getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    public boolean contains(UUID player) {
        return offenders.containsKey(player);
    }

    public boolean accuse(UUID player) {
        if (offenders.putIfAbsent(player, 0) == null) {
            setDirty();
            return true;
        }
        return false;
    }

    public boolean pardon(UUID player) {
        if (offenders.remove(player) != null) {
            setDirty();
            return true;
        }
        return false;
    }

    /** Returns zero outside a vendetta, or the count including the final kill. */
    public int recordIllagerKill(UUID player) {
        Integer count = offenders.get(player);
        if (count == null) return 0;
        int next = count + 1;
        if (next == SERVICE_GOAL) {
            pardon(player);
        } else {
            offenders.put(player, next);
            setDirty();
        }
        return next;
    }

    static TraderBlacklist load(CompoundTag tag, HolderLookup.Provider registries) {
        TraderBlacklist result = new TraderBlacklist();
        CompoundTag service = tag.getCompound("service");
        ListTag entries = tag.getList("offenders", Tag.TAG_STRING);
        for (int i = 0; i < entries.size(); i++) {
            try {
                String key = entries.getString(i);
                int count = service.getInt(key);
                result.offenders.put(UUID.fromString(key), count >= 0 && count < SERVICE_GOAL ? count : 0);
            } catch (IllegalArgumentException ignored) {
                // A malformed entry must not prevent the world loading.
            }
        }
        return result;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag entries = new ListTag();
        // Keep the original UUID list authoritative, including in pre-service saves.
        CompoundTag service = new CompoundTag();
        offenders.forEach((id, count) -> {
            if (count > 0) service.putInt(id.toString(), count);
        });
        tag.put("service", service);
        offenders.keySet().stream().map(UUID::toString).sorted()
            .map(StringTag::valueOf).forEach(entries::add);
        tag.put("offenders", entries);
        return tag;
    }
}
