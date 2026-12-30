/**
 * Much of the following code was adapted from Cyclic's storage bag code.
 * Copyright for portions of the code are held by Samson Basset (Lothrazar)
 * as part of Cyclic, under the MIT license.
 */
package com.tarinoita.solsweetpotato.item.foodcontainer;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** The inside of a lunchbag or lunchbox that the player holds. */
public final class FoodContainer extends AbstractContainerMenu {
    private static final int PLAYERSIZE = 4 * 9;
    private static final int OFFHAND_SLOT = 40;

    public final int nslots;

    private final Inventory playerInventory;
    /** Only on the server. */
    private final @Nullable ItemStack box;
    private final int boxSlot;

    /** On the client: the server sends what is inside like for any other menu. */
    public FoodContainer(FoodContainerItem item, int id, Inventory playerInventory) {
        this(item, id, playerInventory, new SimpleContainer(item.slots), null,
            playerInventory.player.getMainHandItem().getItem() == item ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
    }

    public FoodContainer(FoodContainerItem item, int id, Inventory playerInventory, ItemStack box, InteractionHand hand) {
        this(item, id, playerInventory, new BoxContainer(item, box), box, hand);
    }

    private FoodContainer(FoodContainerItem item, int id, Inventory playerInventory, Container contents, @Nullable ItemStack box, InteractionHand hand) {
        super(item.menu, id);
        this.playerInventory = playerInventory;
        this.box = box;
        this.nslots = item.slots;
        //? if >=1.21.5 {
        this.boxSlot = hand == InteractionHand.MAIN_HAND ? playerInventory.getSelectedSlot() : OFFHAND_SLOT;
        //?} else {
        /*this.boxSlot = hand == InteractionHand.MAIN_HAND ? playerInventory.selected : OFFHAND_SLOT;
        *///?}
        for (int i = 0; i < nslots; i++) addSlot(new FoodSlot(contents, i, slotX(i), slotY(i), playerInventory.player));
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) addSlot(new InventorySlot(9 + row * 9 + column, 8 + column * 18, 84 + row * 18));
        }
        for (int column = 0; column < 9; column++) addSlot(new InventorySlot(column, 8 + column * 18, 142));
    }

    private int slotsPerRow() {
        return nslots > 9 ? nslots / 2 : nslots;
    }

    public int slotX(int index) {
        return (2 * 8 + 9 * 18 - slotsPerRow() * 18) / 2 + index % slotsPerRow() * 18;
    }

    public int slotY(int index) {
        return (nslots > 9 ? 17 + (84 - 36 - 23) / 2 : 17 + 18) + index / slotsPerRow() * 18;
    }

    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {
        // a number key or the off-hand key would take the box away
        if (input == ContainerInput.SWAP && button == boxSlot) return;
        super.clicked(slot, button, input, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || !slot.mayPickup(player)) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack before = stack.copy();
        if (!(index < nslots ? moveItemStackTo(stack, nslots, nslots + PLAYERSIZE, false) : moveItemStackTo(stack, 0, nslots, false))) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        if (stack.getCount() == before.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return before;
    }

    @Override
    public boolean stillValid(Player player) {
        return box == null || playerInventory.getItem(boxSlot) == box;
    }

    /** One of the player's own: the open box stays where it is. */
    private final class InventorySlot extends Slot {
        InventorySlot(int index, int x, int y) {
            //? if >=26.4 {
            super(playerInventory, index, x, y, index < 9 ? Slot.Section.HOTBAR : Slot.Section.INVENTORY);
            //?} else {
            /*super(playerInventory, index, x, y);
            *///?}
        }

        @Override
        public boolean mayPickup(Player player) {
            return getContainerSlot() != boxSlot;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return getContainerSlot() != boxSlot;
        }
    }

    /** Every change goes into the box right away. */
    private static final class BoxContainer extends SimpleContainer {
        private final ItemStack box;
        private boolean loaded;

        BoxContainer(FoodContainerItem item, ItemStack box) {
            super(item.slots);
            this.box = box;
            NonNullList<ItemStack> contents = item.getContents(box);
            for (int i = 0; i < contents.size(); i++) setItem(i, contents.get(i));
            loaded = true;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            if (!loaded) return;
            NonNullList<ItemStack> contents = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
            for (int i = 0; i < contents.size(); i++) contents.set(i, getItem(i));
            FoodContainerItem.setContents(box, contents);
        }
    }
}
