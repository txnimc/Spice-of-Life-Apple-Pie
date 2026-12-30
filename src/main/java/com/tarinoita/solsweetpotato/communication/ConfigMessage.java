package com.tarinoita.solsweetpotato.communication;

import com.tarinoita.solsweetpotato.SOLSweetPotato;
import java.nio.charset.StandardCharsets;
import net.minecraft.network.FriendlyByteBuf;
import toni.lib.networking.ToniPacket;
//? if >=1.21 {
import net.minecraft.network.codec.StreamCodec;
//?} else {
/*import toni.lib.networking.codecs.StreamCodec;
*///?}

/** Server to client: the server's config file. */
public final class ConfigMessage extends ToniPacket<ConfigMessage> {
    final String config;

    public ConfigMessage(String config) {
        super(SOLSweetPotato.MOD_ID, "config", StreamCodec.of(ConfigMessage::write, ConfigMessage::read));
        this.config = config;
    }

    // as bytes: a pack's list of complexities can be longer than the 32767 characters a text may have
    private static void write(FriendlyByteBuf buffer, ConfigMessage message) {
        buffer.writeByteArray(message.config.getBytes(StandardCharsets.UTF_8));
    }

    private static ConfigMessage read(FriendlyByteBuf buffer) {
        return new ConfigMessage(new String(buffer.readByteArray(), StandardCharsets.UTF_8));
    }
}
