package com.tarinoita.solsweetpotato;

import com.tarinoita.solsweetpotato.communication.Network;
import com.tarinoita.solsweetpotato.platform.Platform;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import toni.lib.utils.VersionUtils;

/** Common entry point. Every loader's entry class (platform/&lt;loader&gt;) calls {@link #init} first, on the client and on a dedicated server. */
public final class SOLSweetPotato {
    public static final String MOD_ID = "solapplepie";
    public static final String NAME = "Spice of Life: Apple Pie Edition";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    /** Opens the food book's screen; the client sets it. */
    public static Runnable openFoodBook = () -> { };

    private SOLSweetPotato() {
    }

    public static Identifier resourceLocation(String path) {
        return VersionUtils.resource(MOD_ID, path);
    }

    public static void init(Platform platform) {
        Platform.set(platform);
        Network.register();
        LOGGER.info("{} loaded on {}", NAME, platform.loader());
    }
}
