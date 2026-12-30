package com.tarinoita.solsweetpotato;

import com.tarinoita.solsweetpotato.communication.Network;
import com.tarinoita.solsweetpotato.platform.Platform;
import com.tarinoita.solsweetpotato.tracking.benefits.BenefitsHandler;
import com.tarinoita.solsweetpotato.util.Toml;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;

/** Finds and reads the server's config file. */
public final class ConfigHandler {
    private static final String FILE = SOLSweetPotato.MOD_ID + "-server.toml";
    /** What the default for the 40 points benefit was: there is no such attribute, so it did nothing. */
    private static final String BAD_DEFAULT = "attribute,generic.speed,2", GOOD_DEFAULT = "attribute,generic.movement_speed,0.01";

    private ConfigHandler() {
    }

    /** Before the world loads, so that players already get the right benefits. */
    public static void onServerStart(MinecraftServer server) {
        SOLSweetPotatoConfig.set(read(server));
    }

    /** With /reload and /solapplepie reload. */
    public static void reload(MinecraftServer server) {
        SOLSweetPotatoConfig config = read(server);
        BenefitsHandler.refreshAll(server.getPlayerList().getPlayers(), () -> SOLSweetPotatoConfig.set(config));
        server.getPlayerList().getPlayers().forEach(Network::sync);
    }

    private static SOLSweetPotatoConfig read(MinecraftServer server) {
        // The world's own file, where Forge put it up to version 2.3; then what a modpack ships for new worlds.
        Path world = server.getWorldPath(LevelResource.ROOT).resolve("serverconfig").resolve(FILE);
        Path pack = Platform.get().gameDir().resolve("defaultconfigs").resolve(FILE);
        Path path = Files.exists(world) ? world : Files.exists(pack) ? pack : Platform.get().configDir().resolve(FILE);
        List<String> problems = new ArrayList<>();
        Map<String, Object> file = Map.of();
        boolean write = !Files.exists(path);
        if (!write) {
            try {
                file = new HashMap<>(Toml.parse(Files.readString(path)));
                // an option this version added
                write = path != pack && !SOLSweetPotatoConfig.OPTIONS.complete(file);
            } catch (IOException | Toml.ParseException e) {
                problems.add(e.getMessage() + ". Using the defaults until that is fixed");
            }
        }
        fixDefault(file);
        Map<String, Object> values = SOLSweetPotatoConfig.OPTIONS.read(file, problems);
        SOLSweetPotatoConfig config = new SOLSweetPotatoConfig(values, problems);
        if (write) {
            try {
                Files.createDirectories(path.getParent());
                Files.writeString(path, SOLSweetPotatoConfig.OPTIONS.write(values, true));
            } catch (IOException e) {
                problems.add("can't write it: " + e);
            }
        }
        SOLSweetPotato.LOGGER.info("Config: {}", path.toAbsolutePath().normalize());
        for (String problem : problems) SOLSweetPotato.LOGGER.warn("{}: {}", FILE, problem);
        return config;
    }

    static void fixDefault(Map<String, Object> file) {
        if (!(file.get("Benefits.benefitsUnparsed") instanceof List<?> benefits)) return;
        List<Object> fixed = new ArrayList<>();
        for (Object entry : benefits) {
            if (entry instanceof String text) {
                String[] parts = text.split(";");
                for (int i = 0; i < parts.length; i++) if (parts[i].equals(BAD_DEFAULT)) parts[i] = GOOD_DEFAULT;
                fixed.add(String.join(";", parts));
            } else {
                fixed.add(entry);
            }
        }
        file.put("Benefits.benefitsUnparsed", fixed);
    }
}
