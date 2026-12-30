package com.tarinoita.solsweetpotato.tracking.benefits;

import com.tarinoita.solsweetpotato.SOLSweetPotatoConfig;
import com.tarinoita.solsweetpotato.platform.Platform;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import com.tarinoita.solsweetpotato.tracking.FoodTracker;
import com.tarinoita.solsweetpotato.util.Game;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;

/**
 * All updates to food diversity benefits go through this class. What a player gets for one attribute is a single
 * modifier with a fixed id that isn't saved: it is set again whenever the player loads, so it can never add up.
 */
public final class BenefitsHandler {
    private BenefitsHandler() {
    }

    /** Gives the player the benefits of this diversity and takes away the others. Health keeps its share of the maximum. */
    public static void updateBenefits(Player player, double diversity) {
        if (!(player instanceof ServerPlayer)) return;
        float health = player.getHealth(), oldMax = player.getMaxHealth();
        apply(player, diversity);
        rescale(player, health, oldMax);
    }

    public static void updatePlayer(Player player) {
        if (player instanceof ServerPlayer) updateBenefits(player, FoodList.get(player).foodDiversity());
    }

    /** Without touching the player's health: for a player that is just loading or respawning. */
    public static void restore(ServerPlayer player) {
        apply(player, FoodList.get(player).foodDiversity());
    }

    public static void removeAllBenefits(Player player) {
        if (!(player instanceof ServerPlayer)) return;
        FoodList.get(player).activeEffects.clear();
        for (List<Benefit> benefits : SOLSweetPotatoConfig.getBenefits()) {
            for (Benefit benefit : benefits) {
                AttributeInstance attribute = benefit instanceof AttributeBenefit ? Game.attribute(player, benefit.getName()) : null;
                if (attribute != null) Game.setModifier(attribute, modifierId(benefit.getName()), 0);
            }
        }
    }

    /** Takes the benefits away under the old rules and gives them again under the ones that {@code change} brings. */
    public static void refreshAll(List<ServerPlayer> players, Runnable change) {
        Map<ServerPlayer, float[]> before = new HashMap<>();
        for (ServerPlayer player : players) {
            before.put(player, new float[] {player.getHealth(), player.getMaxHealth()});
            removeAllBenefits(player);
        }
        change.run();
        before.forEach((player, health) -> {
            restore(player);
            rescale(player, health[0], health[1]);
        });
    }

    private static void apply(Player player, double diversity) {
        FoodList foods = FoodList.get(player);
        boolean enough = foods.getFoodsEaten() >= SOLSweetPotatoConfig.minFoodsToActivate();
        Map<String, Double> attributes = new LinkedHashMap<>();
        Map<String, EffectBenefit> effects = new LinkedHashMap<>();
        for (List<Benefit> benefits : SOLSweetPotatoConfig.getBenefits()) {
            for (Benefit benefit : benefits) {
                boolean active = enough && benefit.isActive(diversity);
                if (benefit instanceof AttributeBenefit) attributes.merge(benefit.getName(), active ? benefit.getValue() : 0, Double::sum);
                // of the same effect only the one with the highest threshold
                else if (active) effects.put(benefit.getName(), (EffectBenefit) benefit);
            }
        }
        attributes.forEach((name, amount) -> {
            AttributeInstance attribute = Game.attribute(player, name);
            if (attribute != null) Game.setModifier(attribute, modifierId(name), amount);
        });
        foods.activeEffects.clear();
        foods.activeEffects.addAll(effects.values());
    }

    private static String modifierId(String attribute) {
        return "benefits/" + attribute.replace(':', '/');
    }

    private static void rescale(Player player, float health, float oldMax) {
        float max = player.getMaxHealth();
        // First Aid has health for each body part and does this itself
        if (max == oldMax || !player.isAlive() || Platform.get().isModLoaded("firstaid")) return;
        player.setHealth(health * max / oldMax);
    }

    public static void tick(ServerPlayer player) {
        if (player.tickCount % 10 != 0 || !player.isAlive() || !FoodTracker.counts(player)) return;
        for (EffectBenefit effect : FoodList.get(player).activeEffects) effect.tick(player);
    }

    /** All benefits, those the player has first; works on the client. */
    public static List<BenefitInfo> getBenefitInfo(double diversity, int foodsEaten) {
        boolean enough = foodsEaten >= SOLSweetPotatoConfig.minFoodsToActivate();
        List<BenefitInfo> active = new ArrayList<>(), inactive = new ArrayList<>();
        for (List<Benefit> benefits : SOLSweetPotatoConfig.getBenefits()) {
            for (Benefit benefit : benefits) {
                boolean has = enough && benefit.isActive(diversity);
                (has ? active : inactive).add(new BenefitInfo(benefit, has));
            }
        }
        active.addAll(inactive);
        return active;
    }
}
