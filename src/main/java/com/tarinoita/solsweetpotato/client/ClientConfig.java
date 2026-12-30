package com.tarinoita.solsweetpotato.client;

import com.tarinoita.solsweetpotato.SOLSweetPotato;
import com.tarinoita.solsweetpotato.platform.Platform;
import com.tarinoita.solsweetpotato.util.Options;
import com.tarinoita.solsweetpotato.util.Toml;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** config/solapplepie-client.toml, read when the game starts. */
public final class ClientConfig {
    private static final Options OPTIONS = new Options()
        .add("miscellaneous", "isFoodTooltipEnabled", true,
            "If true, foods indicate in their tooltips the last time they've been eaten, and their current diversity contribution.")
        .add("miscellaneous", "shouldShowInactiveBenefits", true,
            "If true, the food book lists benefits that you haven't acquired yet, in addition to the ones you have.");

    private static boolean foodTooltip = true, inactiveBenefits = true;

    private ClientConfig() {
    }

    public static void load() {
        Path path = Platform.get().configDir().resolve(SOLSweetPotato.MOD_ID + "-client.toml");
        try {
            List<String> problems = new ArrayList<>();
            boolean exists = Files.exists(path);
            Map<String, Object> values = OPTIONS.read(exists ? Toml.parse(Files.readString(path)) : Map.of(), problems);
            if (!exists) {
                Files.createDirectories(path.getParent());
                Files.writeString(path, OPTIONS.write(values, true));
            }
            foodTooltip = (Boolean) values.get("miscellaneous.isFoodTooltipEnabled");
            inactiveBenefits = (Boolean) values.get("miscellaneous.shouldShowInactiveBenefits");
            for (String problem : problems) SOLSweetPotato.LOGGER.warn("{}: {}", path.getFileName(), problem);
        } catch (IOException | Toml.ParseException e) {
            SOLSweetPotato.LOGGER.warn("{}: {}. Using the defaults", path.getFileName(), e.getMessage());
        }
    }

    public static boolean isFoodTooltipEnabled() {
        return foodTooltip;
    }

    public static boolean shouldShowInactiveBenefits() {
        return inactiveBenefits;
    }
}
