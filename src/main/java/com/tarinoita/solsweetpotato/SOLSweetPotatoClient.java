package com.tarinoita.solsweetpotato;

import com.tarinoita.solsweetpotato.client.ClientConfig;
import com.tarinoita.solsweetpotato.client.gui.FoodBookScreen;
import com.tarinoita.solsweetpotato.communication.Network;
import com.tarinoita.solsweetpotato.integration.AppleSkin;
import com.tarinoita.solsweetpotato.platform.Platform;

/** Client-only setup, called by each loader's client entry after {@link SOLSweetPotato#init}. Never runs on a dedicated server. */
public final class SOLSweetPotatoClient {
    private SOLSweetPotatoClient() {
    }

    public static void init() {
        ClientConfig.load();
        SOLSweetPotato.openFoodBook = FoodBookScreen::open;
        Network.registerClient();
        if (Platform.get().isModLoaded("appleskin")) AppleSkin.init();
    }
}
