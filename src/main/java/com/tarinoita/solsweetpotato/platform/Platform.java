package com.tarinoita.solsweetpotato.platform;

import java.nio.file.Path;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * What the mod needs from the mod loader: the seam between the shared code and platform/fabric, platform/neoforge
 * and platform/forge. Each loader's entry class implements it and passes itself to SOLSweetPotato.init. Add a method here
 * (and to every entry) instead of calling a loader API from shared code.
 */
public interface Platform {
    /** "fabric", "neoforge" or "forge". */
    String loader();

    boolean isClient();

    Path gameDir();

    Path configDir();

    boolean isModLoaded(String modId);

    /**
     * Something was eaten in another way than from the hand: tells the mod loader, so that other mods hear of it, and
     * with that our own food list.
     *
     * @param left what is left of it
     * @return what is left, when another mod changed that
     */
    ItemStack finishedEating(ServerPlayer player, ItemStack food, ItemStack left);

    static Platform get() {
        return Holder.current;
    }

    static void set(Platform platform) {
        Holder.current = platform;
    }

    final class Holder {
        private static volatile Platform current;

        private Holder() {
        }
    }
}
