package io.github.heatwaveqc.traders.vengeance.state;

import io.github.heatwaveqc.traders.vengeance.runtime.VengeanceRules;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TraderBlacklistTest {
    @Test
    void serviceOnlyCountsForActiveOffendersAndClearsOnlyThePlayerAt500() {
        UUID player = UUID.randomUUID();
        UUID other = UUID.randomUUID();
        Map<UUID, Integer> offenders = new HashMap<>();
        assertEquals(0, VengeanceRules.recordIllagerKill(offenders, player));
        assertTrue(offenders.isEmpty());

        offenders.put(player, 0);
        offenders.put(other, 498);
        for (int i = 1; i <= 499; i++) {
            assertEquals(i, VengeanceRules.recordIllagerKill(offenders, player));
        }
        assertTrue(offenders.containsKey(player));
        assertEquals(499, VengeanceRules.recordIllagerKill(offenders, other));
        assertEquals(500, VengeanceRules.recordIllagerKill(offenders, player));
        assertFalse(offenders.containsKey(player));
        assertEquals(0, VengeanceRules.recordIllagerKill(offenders, player));
        assertEquals(500, VengeanceRules.recordIllagerKill(offenders, other));
        assertTrue(offenders.isEmpty());
    }
}
