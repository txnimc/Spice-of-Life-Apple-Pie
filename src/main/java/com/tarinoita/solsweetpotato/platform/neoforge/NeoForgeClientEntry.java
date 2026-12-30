package com.tarinoita.solsweetpotato.platform.neoforge;

//? if neoforge {
/*import com.tarinoita.solsweetpotato.SOLSweetPotato;
import com.tarinoita.solsweetpotato.SOLSweetPotatoClient;
import com.tarinoita.solsweetpotato.client.FoodContainerScreen;
import com.tarinoita.solsweetpotato.item.SOLSweetPotatoItems;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
//? if >=26.4 {
/^import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
^///?} else {
/^import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
^///?}

// A second @Mod class for the client only: a dedicated server never loads it.
@Mod(value = SOLSweetPotato.MOD_ID, dist = Dist.CLIENT)
public final class NeoForgeClientEntry {
    public NeoForgeClientEntry(IEventBus modBus) {
        SOLSweetPotatoClient.init();
        //? if >=26.4 {
        /^modBus.addListener((RegisterEvent event) -> {
            if (!event.getRegistryKey().equals(ClientRegistries.MENU_SCREEN)) return;
            for (FoodContainerItem box : SOLSweetPotatoItems.containers()) event.register(ClientRegistries.MENU_SCREEN, BuiltInRegistries.ITEM.getKey(box), FoodContainerScreen::constructor);
        });
        ^///?} else {
        /^modBus.addListener((RegisterMenuScreensEvent event) -> {
            for (FoodContainerItem box : SOLSweetPotatoItems.containers()) event.register(box.menu, FoodContainerScreen::new);
        });
        ^///?}
    }
}
*///?}
