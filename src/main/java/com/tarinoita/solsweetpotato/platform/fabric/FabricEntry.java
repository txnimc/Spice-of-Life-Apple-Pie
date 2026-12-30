package com.tarinoita.solsweetpotato.platform.fabric;

//? fabric {
import com.tarinoita.solsweetpotato.SOLSweetPotato;
import com.tarinoita.solsweetpotato.platform.Platform;
import com.tarinoita.solsweetpotato.command.FoodListCommand;
import com.tarinoita.solsweetpotato.item.SOLSweetPotatoItems;
import com.tarinoita.solsweetpotato.tracking.FoodTracker;
import java.nio.file.Path;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class FabricEntry implements ModInitializer, Platform {
    @Override
    public void onInitialize() {
        SOLSweetPotato.init(this);
        SOLSweetPotatoItems.registerItems((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        SOLSweetPotatoItems.registerMenus((id, menu) -> Registry.register(BuiltInRegistries.MENU, id, menu));
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> FoodListCommand.register(dispatcher));
    }

    @Override
    public String loader() {
        return "fabric";
    }

    @Override
    public boolean isClient() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
    }

    @Override
    public Path gameDir() {
        return FabricLoader.getInstance().getGameDir();
    }

    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public boolean isModLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    @Override
    public ItemStack finishedEating(ServerPlayer player, ItemStack food, ItemStack left) {
        FoodTracker.onFoodEaten(player, food);
        return left;
    }
}
//?}
