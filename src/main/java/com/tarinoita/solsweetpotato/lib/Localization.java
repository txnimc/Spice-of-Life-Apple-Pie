package com.tarinoita.solsweetpotato.lib;

import com.tarinoita.solsweetpotato.SOLSweetPotato;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class Localization {
    /** e.g. keyString("tooltip", "disabled") -> "tooltip.solapplepie.disabled" */
    public static String keyString(String domain, String path) {
        return domain + "." + SOLSweetPotato.MOD_ID + "." + path;
    }

    /** In the player's language; for the client only. */
    public static String localized(String domain, String path, Object... args) {
        String text = Language.getInstance().getOrDefault(keyString(domain, path));
        try {
            return String.format(text, args);
        } catch (java.util.IllegalFormatException e) {
            return text;
        }
    }

    public static MutableComponent localizedComponent(String domain, String path, Object... args) {
        return Component.translatable(keyString(domain, path), args);
    }

    private Localization() {
    }
}
