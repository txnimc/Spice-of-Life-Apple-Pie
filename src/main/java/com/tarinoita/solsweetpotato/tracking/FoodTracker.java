package com.tarinoita.solsweetpotato.tracking;

import com.tarinoita.solsweetpotato.SOLSweetPotatoConfig;
import com.tarinoita.solsweetpotato.communication.Network;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import com.tarinoita.solsweetpotato.platform.Platform;
import com.tarinoita.solsweetpotato.tracking.benefits.BenefitsHandler;
import com.tarinoita.solsweetpotato.util.Edible;
import com.tarinoita.solsweetpotato.util.Game;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What happens to a player that matters for their food list. */
public final class FoodTracker {
    private FoodTracker() {
    }

    /** Whether what the player does counts in their game mode. */
    public static boolean counts(ServerPlayer player) {
        return !SOLSweetPotatoConfig.limitProgressionToSurvival() || Game.inSurvival(player);
    }

    /** @param stack as it was before the player finished it */
    public static void onFoodEaten(ServerPlayer player, ItemStack stack) {
        // a lunchbox reports the food it had in it
        if (stack.getItem() instanceof FoodContainerItem || !counts(player)) return;
        if (stack.getItem() != Items.CAKE && Edible.of(stack, player) == null) return;
        updateFoodList(FoodInstance.of(stack, player), player);
    }

    /** Only when a slice was really eaten. With Farmer's Delight it counts as its cake slice. */
    public static void onCakeEaten(ServerPlayer player) {
        Item slice = Platform.get().isModLoaded("farmersdelight")
            ? BuiltInRegistries.ITEM.getOptional(Identifier.tryParse("farmersdelight:cake_slice")).orElse(Items.CAKE) : Items.CAKE;
        Platform.get().finishedEating(player, new ItemStack(slice), ItemStack.EMPTY);
    }

    public static void updateFoodList(Item food, Player player) {
        updateFoodList(new FoodInstance(food), player);
    }

    public static void updateFoodList(FoodInstance food, Player player) {
        FoodList foods = FoodList.get(player);
        foods.addFood(food);
        BenefitsHandler.updateBenefits(player, foods.foodDiversity());
        Network.syncFoodList(player);
    }

    public static void onLoaded(ServerPlayer player, CompoundTag saved) {
        FoodList.get(player).deserializeNBT(saved);
        Game.removeLeftovers(player);
        BenefitsHandler.restore(player);
    }

    /** @param alive back from the End rather than from death */
    public static void onRespawn(ServerPlayer player, ServerPlayer old, boolean alive) {
        if (alive || !SOLSweetPotatoConfig.shouldResetOnDeath()) FoodList.get(player).deserializeNBT(FoodList.get(old).serializeNBT());
        BenefitsHandler.restore(player);
        // it was filled up before the benefits were there
        if (!alive) player.setHealth(player.getMaxHealth());
    }

    public static void onTick(ServerPlayer player) {
        FoodList foods = FoodList.get(player);
        if (!foods.started) {
            // a player who is new to this world has nothing to load
            foods.started = true;
            BenefitsHandler.restore(player);
        }
        Network.sendUnsent(player, foods);
        BenefitsHandler.tick(player);
    }
}
