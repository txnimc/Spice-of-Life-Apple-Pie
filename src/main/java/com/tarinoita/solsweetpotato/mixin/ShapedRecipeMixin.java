package com.tarinoita.solsweetpotato.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** A lunchbox made from a lunchbag, or a golden one from a lunchbox, still has the food in it. */
@Mixin(ShapedRecipe.class)
public abstract class ShapedRecipeMixin {
    //? if >=26.1 {
    @ModifyReturnValue(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private ItemStack solapplepie$keepFood(ItemStack result, net.minecraft.world.item.crafting.CraftingInput input) {
        for (int i = 0; i < input.size(); i++) FoodContainerItem.copyContents(input.getItem(i), result);
        return result;
    }
    //?} else if >=1.21 {
    /*@ModifyReturnValue(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private ItemStack solapplepie$keepFood(ItemStack result, net.minecraft.world.item.crafting.CraftingInput input) {
        for (int i = 0; i < input.size(); i++) FoodContainerItem.copyContents(input.getItem(i), result);
        return result;
    }
    *///?} else {
    /*@ModifyReturnValue(method = "assemble(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private ItemStack solapplepie$keepFood(ItemStack result, net.minecraft.world.inventory.CraftingContainer input) {
        for (int i = 0; i < input.getContainerSize(); i++) FoodContainerItem.copyContents(input.getItem(i), result);
        return result;
    }
    *///?}
}
