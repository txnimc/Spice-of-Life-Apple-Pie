package com.tarinoita.solsweetpotato.communication;

import com.tarinoita.solsweetpotato.SOLSweetPotato;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import toni.lib.networking.ToniPacket;
//? if >=1.21 {
import net.minecraft.network.codec.StreamCodec;
//?} else {
/*import toni.lib.networking.codecs.StreamCodec;
*///?}

/** Server to client: what the player has eaten. */
public final class FoodListMessage extends ToniPacket<FoodListMessage> {
    final CompoundTag foods;

    public FoodListMessage(CompoundTag foods) {
        super(SOLSweetPotato.MOD_ID, "foods", StreamCodec.of(FoodListMessage::write, FoodListMessage::read));
        this.foods = foods;
    }

    private static void write(FriendlyByteBuf buffer, FoodListMessage message) {
        buffer.writeNbt(message.foods);
    }

    private static FoodListMessage read(FriendlyByteBuf buffer) {
        CompoundTag foods = buffer.readNbt();
        return new FoodListMessage(foods == null ? new CompoundTag() : foods);
    }
}
