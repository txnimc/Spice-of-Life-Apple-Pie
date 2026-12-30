package com.tarinoita.solsweetpotato.tracking.benefits;

import com.tarinoita.solsweetpotato.util.Game;
import net.minecraft.world.entity.player.Player;

/** Keeps an effect going. */
public final class EffectBenefit extends Benefit {
    private static final int DURATION = 300;
    private static final int REAPPLY_DURATION = 200;

    public EffectBenefit(String name, double value, double threshold, boolean detriment) {
        super("effect", name, value, threshold, detriment);
    }

    void tick(Player player) {
        Game.keepEffect(player, getName(), (int) getValue(), DURATION, REAPPLY_DURATION);
    }
}
