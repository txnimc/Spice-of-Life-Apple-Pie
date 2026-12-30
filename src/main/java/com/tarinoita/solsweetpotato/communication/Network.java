package com.tarinoita.solsweetpotato.communication;

import com.tarinoita.solsweetpotato.SOLSweetPotatoConfig;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class Network {
    private Network() {
    }

    /** Both sides, while the mod loads. */
    public static void register() {
        new ConfigMessage("").registerType();
        new FoodListMessage(new CompoundTag()).registerType();
    }

    public static void registerClient() {
        new ConfigMessage("").registerClientHandler(message -> SOLSweetPotatoConfig.acceptFromServer(message.config));
        new FoodListMessage(new CompoundTag()).registerClientHandler(message -> FoodList.CLIENT.deserializeNBT(message.foods));
    }

    public static void syncFoodList(Player player) {
        if (!(player instanceof ServerPlayer target)) return;
        FoodList foods = FoodList.get(target);
        foods.foodsUnsent = true;
        // while the player is joining, their first tick does it
        if (foods.started) sendUnsent(target, foods);
    }

    /** The rules as well. */
    public static void sync(ServerPlayer player) {
        FoodList.get(player).rulesUnsent = true;
        syncFoodList(player);
    }

    /** A client can't take it right away when it has only just joined. */
    public static void sendUnsent(ServerPlayer player, FoodList foods) {
        if (foods.rulesUnsent) {
            ConfigMessage message = new ConfigMessage(SOLSweetPotatoConfig.forClients());
            if (!message.canSend(player)) return;
            message.send(player);
            foods.rulesUnsent = false;
        }
        if (foods.foodsUnsent) {
            new FoodListMessage(foods.serializeNBT()).send(player);
            foods.foodsUnsent = false;
        }
    }
}
