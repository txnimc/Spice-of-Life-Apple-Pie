package com.tarinoita.solsweetpotato.platform.forge;

//? forge {
/*import com.tarinoita.solsweetpotato.client.FoodContainerScreen;
import com.tarinoita.solsweetpotato.item.SOLSweetPotatoItems;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import net.minecraft.client.gui.screens.MenuScreens;

/^* Apart from the entry class, which a dedicated server loads too. ^/
final class ForgeClient {
    private ForgeClient() {
    }

    static void registerScreens() {
        for (FoodContainerItem box : SOLSweetPotatoItems.containers()) MenuScreens.register(box.menu, FoodContainerScreen::new);
    }
}
*///?}
