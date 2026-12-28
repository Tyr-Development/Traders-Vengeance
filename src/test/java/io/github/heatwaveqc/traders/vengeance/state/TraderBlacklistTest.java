package io.github.heatwaveqc.traders.vengeance.state;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TraderBlacklistTest {
    @Test
    void serviceSurvivesReloadAndRepeatOffensesButEndsWithTheVendetta() {
        UUID player = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        TraderBlacklist list = new TraderBlacklist();
        assertEquals(0, list.recordIllagerKill(player));
        list.accuse(player);
        list.accuse(other);
        assertEquals(1, list.recordIllagerKill(other));
        for (int i = 1; i <= 499; i++) assertEquals(i, list.recordIllagerKill(player));
        assertFalse(list.accuse(player));

        list = TraderBlacklist.load(list.save(new CompoundTag(), null), null);
        assertTrue(list.contains(player));
        assertEquals(500, list.recordIllagerKill(player));
        assertFalse(list.contains(player));
        assertEquals(0, list.recordIllagerKill(player));
        assertEquals(2, list.recordIllagerKill(other));
        assertTrue(list.accuse(player));
        assertEquals(1, list.recordIllagerKill(player));
    }

    @Test
    void legacyOffendersStartAtZeroAndManualPardonDiscardsProgress() {
        UUID player = UUID.randomUUID();
        ListTag entries = new ListTag();
        entries.add(StringTag.valueOf(player.toString()));
        CompoundTag legacy = new CompoundTag();
        legacy.put("offenders", entries);
        TraderBlacklist list = TraderBlacklist.load(legacy, null);
        assertEquals(1, list.recordIllagerKill(player));
        assertTrue(list.pardon(player));
        assertFalse(list.pardon(player));

        list = TraderBlacklist.load(list.save(new CompoundTag(), null), null);
        assertFalse(list.contains(player));
        assertTrue(list.accuse(player));
        assertEquals(1, list.recordIllagerKill(player));
    }
}
