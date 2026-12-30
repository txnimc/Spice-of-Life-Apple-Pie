package com.tarinoita.solsweetpotato.item.foodcontainer;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class FoodSlot extends Slot {
    private final Player player;

    public FoodSlot(Container container, int index, int x, int y, Player player) {
        //? if >=26.4 {
        super(container, index, x, y, Slot.Section.CONTAINER);
        //?} else {
        /*super(container, index, x, y);
        *///?}
        this.player = player;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return FoodContainerItem.canHold(stack, player);
    }
}
