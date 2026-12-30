package com.tarinoita.solsweetpotato.mixin;

import com.tarinoita.solsweetpotato.tracking.FoodHolder;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import com.tarinoita.solsweetpotato.tracking.FoodTracker;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=1.21.6 {
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
//?}

/** Every player has a food list, saved with them. */
@Mixin(Player.class)
public abstract class PlayerMixin implements FoodHolder {
    /** Where Forge saved it up to version 2.3, under the same name. */
    @Unique private static final String solapplepie$OLD_KEY = "ForgeCaps";

    @Unique private final FoodList solapplepie$foodList = new FoodList();

    @Override
    public FoodList solapplepie$foodList() {
        return solapplepie$foodList;
    }

    // The game reads the health before the benefits are there and cuts it to what fits without them: set it again.
    //? if >=1.21.6 {
    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void solapplepie$save(ValueOutput output, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer) output.store(FoodList.SAVE_KEY, CompoundTag.CODEC, solapplepie$foodList.serializeNBT());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void solapplepie$load(ValueInput input, CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer player)) return;
        CompoundTag saved = input.read(FoodList.SAVE_KEY, CompoundTag.CODEC).orElse(null);
        if (saved == null) saved = input.read(solapplepie$OLD_KEY, CompoundTag.CODEC).map(old -> old.getCompoundOrEmpty(FoodList.SAVE_KEY)).orElse(null);
        if (saved == null) return;
        FoodTracker.onLoaded(player, saved);
        player.setHealth(input.getFloatOr("Health", player.getMaxHealth()));
    }
    //?} else {
    /*@Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void solapplepie$save(CompoundTag tag, CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer) tag.put(FoodList.SAVE_KEY, solapplepie$foodList.serializeNBT());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void solapplepie$load(CompoundTag tag, CallbackInfo ci) {
        if (!((Object) this instanceof ServerPlayer player)) return;
        CompoundTag saved = tag.contains(FoodList.SAVE_KEY) ? tag.getCompound(FoodList.SAVE_KEY) : tag.getCompound(solapplepie$OLD_KEY).getCompound(FoodList.SAVE_KEY);
        FoodTracker.onLoaded(player, saved);
        if (tag.contains("Health")) player.setHealth(tag.getFloat("Health"));
    }
    *///?}
}
