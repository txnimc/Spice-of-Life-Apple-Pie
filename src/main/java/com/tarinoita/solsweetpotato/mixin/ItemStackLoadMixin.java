package com.tarinoita.solsweetpotato.mixin;

//? if forge {
/*import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

// Lunchboxes saved by 2.3 and older. Item.initCapabilities is too late: Forge only calls it when someone asks for a capability.
@Mixin(ItemStack.class)
public abstract class ItemStackLoadMixin {
    @ModifyVariable(method = "of", at = @At("HEAD"), argsOnly = true)
    private static CompoundTag solapplepie$migrateLunchbox(CompoundTag stack) {
        return FoodContainerItem.migrate(stack);
    }
}
*///?}
