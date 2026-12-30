package com.tarinoita.solsweetpotato.mixin;

// NeoForge and Forge have an event for it, which the entry classes listen to.
//? if fabric {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.tarinoita.solsweetpotato.tracking.FoodTracker;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @WrapOperation(method = "completeUsingItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;finishUsingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack solapplepie$eat(ItemStack stack, Level level, LivingEntity user, Operation<ItemStack> original) {
        if (!(user instanceof ServerPlayer player)) return original.call(stack, level, user);
        ItemStack food = stack.copy();
        ItemStack left = original.call(stack, level, user);
        FoodTracker.onFoodEaten(player, food);
        return left;
    }
}
//?}
