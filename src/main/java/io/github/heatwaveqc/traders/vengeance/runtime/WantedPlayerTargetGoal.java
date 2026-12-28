package io.github.heatwaveqc.traders.vengeance.runtime;

import io.github.heatwaveqc.traders.vengeance.state.TraderBlacklist;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.util.FakePlayer;

/** Never retain vendetta targeting after the owner pardons a player. */
public final class WantedPlayerTargetGoal extends NearestAttackableTargetGoal<Player> {
    private final ServerLevel world;

    public WantedPlayerTargetGoal(Mob defender, ServerLevel world) {
        super(defender, Player.class, 10, true, false,
            candidate -> isWanted(world, candidate));
        this.world = world;
    }

    static boolean isWanted(ServerLevel world, LivingEntity target) {
        return target instanceof ServerPlayer player && !(player instanceof FakePlayer)
            && !player.isCreative() && !player.isSpectator()
            && TraderBlacklist.get(world).contains(player.getUUID());
    }

    @Override
    public boolean canContinueToUse() {
        return isWanted(world, mob.getTarget()) && super.canContinueToUse();
    }
}
