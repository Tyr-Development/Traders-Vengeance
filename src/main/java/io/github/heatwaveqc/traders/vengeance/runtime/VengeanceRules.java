package io.github.heatwaveqc.traders.vengeance.runtime;

import java.util.Map;
import java.util.UUID;

/** Pure selection rules; easy to test without launching Minecraft. */
public final class VengeanceRules {
    public static final int SEA_LEVEL_TOLERANCE = 10;
    public static final int SIGN_RADIUS = 32;
    // Each vanilla search checks up to ten columns; cap total work to 30.
    public static final int TRADER_POSITION_GROUPS = 3;

    public static final int SERVICE_GOAL = 500;

    private VengeanceRules() {}

    /** Return zero outside a vendetta and remove the offender on the final kill. */
    public static int recordIllagerKill(Map<UUID, Integer> offenders, UUID player) {
        Integer count = offenders.get(player);
        if (count == null) return 0;
        int next = count + 1;
        if (next == SERVICE_GOAL) offenders.remove(player);
        else offenders.put(player, next);
        return next;
    }

    /** Only hits which changed health count as an attack; shields/canceled hits do not. */
    public static boolean isActualHealthDamage(float appliedDamage) {
        return appliedDamage > 0.0F;
    }

    /** A continuing Priest target is not a new crime after the Hero pardon. */
    public static boolean isNewPriestTarget(UUID lastTarget, UUID observedTarget) {
        return observedTarget != null && !observedTarget.equals(lastTarget);
    }

    public static boolean nearSeaLevel(int feetY, int seaLevel) {
        return Math.abs(feetY - seaLevel) <= SEA_LEVEL_TOLERANCE;
    }

    public static boolean markedSign(String line) {
        return line != null && (
            line.trim().equalsIgnoreCase("No Soliciting")
            || line.trim().equalsIgnoreCase("[No Soliciting]")
        );
    }
}
