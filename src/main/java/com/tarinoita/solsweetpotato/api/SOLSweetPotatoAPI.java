package com.tarinoita.solsweetpotato.api;

import com.tarinoita.solsweetpotato.communication.Network;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import net.minecraft.world.entity.player.Player;

/** Provides a stable API for interfacing with Spice of Life: Apple Pie Edition. */
public final class SOLSweetPotatoAPI {
    private SOLSweetPotatoAPI() {
    }

    /** Retrieves the {@link FoodCapability} for the given player. */
    public static FoodCapability getFoodCapability(Player player) {
        return FoodList.get(player);
    }

    /** Synchronizes the food list for the given player to the client. */
    public static void syncFoodList(Player player) {
        Network.syncFoodList(player);
    }
}
