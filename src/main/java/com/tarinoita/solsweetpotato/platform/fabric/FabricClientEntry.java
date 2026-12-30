package com.tarinoita.solsweetpotato.platform.fabric;

//? fabric {
import com.tarinoita.solsweetpotato.SOLSweetPotatoClient;
import com.tarinoita.solsweetpotato.client.FoodContainerScreen;
import com.tarinoita.solsweetpotato.item.SOLSweetPotatoItems;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import net.fabricmc.api.ClientModInitializer;
//?}
//? if fabric && <26.4 {
/*import net.minecraft.client.gui.screens.MenuScreens;
*///?}
//? if fabric && >=26.4 {
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
//?}

//? fabric {

public final class FabricClientEntry implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        SOLSweetPotatoClient.init();
        for (FoodContainerItem box : SOLSweetPotatoItems.containers()) {
            //? if >=26.4 {
            Registry.register(BuiltInClientRegistries.MENU_SCREEN, BuiltInRegistries.ITEM.getKey(box), FoodContainerScreen.constructor());
            //?} else {
            /*MenuScreens.register(box.menu, FoodContainerScreen::new);
            *///?}
        }
    }
}
//?}
