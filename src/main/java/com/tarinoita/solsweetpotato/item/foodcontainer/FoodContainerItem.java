package com.tarinoita.solsweetpotato.item.foodcontainer;

import com.tarinoita.solsweetpotato.SOLSweetPotatoConfig;
import com.tarinoita.solsweetpotato.integration.Origins;
import com.tarinoita.solsweetpotato.platform.Platform;
import com.tarinoita.solsweetpotato.tracking.FoodInstance;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import com.tarinoita.solsweetpotato.util.Edible;
import com.tarinoita.solsweetpotato.util.Game;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.ItemContainerContents;
//?} else {
/*import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.ContainerHelper;
*///?}
//? if <1.21.2 {
/*import net.minecraft.world.InteractionResultHolder;
*///?}

/** A lunchbag or lunchbox: eating from it takes the food inside that is best for the diversity. Crouching opens it. */
public final class FoodContainerItem extends Item {
    private static final String ITEMS_KEY = "Items";

    public final int slots;
    /** Set when the menus are registered. */
    public MenuType<FoodContainer> menu;

    public FoodContainerItem(Properties properties, int slots) {
        // food without any value: that is what makes it something to eat for the game and for other mods
        super(properties.stacksTo(1).food(new FoodProperties.Builder().build()));
        this.slots = slots;
    }

    // --- what is inside ---

    /** Copies: {@link #setContents} puts changes back. */
    public NonNullList<ItemStack> getContents(ItemStack box) {
        NonNullList<ItemStack> contents = NonNullList.withSize(slots, ItemStack.EMPTY);
        //? if >=1.21 {
        box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(contents);
        //?} else {
        /*if (box.getTag() != null) ContainerHelper.loadAllItems(box.getTag(), contents);
        *///?}
        return contents;
    }

    public static void setContents(ItemStack box, NonNullList<ItemStack> contents) {
        boolean empty = contents.stream().allMatch(ItemStack::isEmpty);
        //? if >=1.21 {
        if (empty) box.remove(DataComponents.CONTAINER);
        else box.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents));
        //?} else {
        /*if (empty) box.removeTagKey(ITEMS_KEY);
        else ContainerHelper.saveAllItems(box.getOrCreateTag(), contents);
        *///?}
    }

    /** For recipes that make a bigger one out of it. */
    public static void copyContents(ItemStack from, ItemStack to) {
        if (!(from.getItem() instanceof FoodContainerItem old) || !(to.getItem() instanceof FoodContainerItem box)) return;
        NonNullList<ItemStack> contents = NonNullList.withSize(Math.max(old.slots, box.slots), ItemStack.EMPTY);
        NonNullList<ItemStack> before = old.getContents(from);
        for (int i = 0; i < before.size(); i++) contents.set(i, before.get(i));
        setContents(to, contents);
    }

    //? if forge {
    /*// Up to 2.3 the food was in a Forge capability, which only the server knew: puts it where it is now. The old place
    // is emptied, or the food would come back each time the box is loaded.
    public static CompoundTag migrate(CompoundTag stack) {
        CompoundTag capabilities = stack.getCompound("ForgeCaps");
        if (!(capabilities.getCompound("Parent").get(ITEMS_KEY) instanceof net.minecraft.nbt.ListTag items)) return stack;
        Identifier id = Identifier.tryParse(stack.getString("id"));
        if (id == null || !(BuiltInRegistries.ITEM.get(id) instanceof FoodContainerItem)) return stack;
        CompoundTag migrated = stack.copy();
        migrated.getCompound("ForgeCaps").remove("Parent");
        if (migrated.getCompound("ForgeCaps").isEmpty()) migrated.remove("ForgeCaps");
        CompoundTag tag = migrated.getCompound("tag");
        if (!items.isEmpty() && !tag.contains(ITEMS_KEY)) {
            tag.put(ITEMS_KEY, items.copy());
            migrated.put("tag", tag);
        }
        return migrated;
    }
    *///?}

    public static boolean canHold(ItemStack stack, Player player) {
        return !stack.isEmpty() && !(stack.getItem() instanceof FoodContainerItem) && Edible.of(stack, player) != null
            && SOLSweetPotatoConfig.isAllowedInLunchbox(stack.getItem());
    }

    /** -1 when there is nothing for this player. */
    public static int getBestFoodSlot(NonNullList<ItemStack> contents, Player player) {
        FoodList foods = FoodList.get(player);
        double best = -Double.MAX_VALUE;
        int slot = -1;
        for (int i = 0; i < contents.size(); i++) {
            ItemStack food = contents.get(i);
            if (food.isEmpty() || Edible.of(food, player) == null || Origins.prevents(player, food)) continue;
            double change = foods.simulateFoodAdd(FoodInstance.of(food, player));
            if (change > best) {
                best = change;
                slot = i;
            }
        }
        return slot;
    }

    /** What the player would eat now; empty when there is nothing. */
    public ItemStack getBestFood(ItemStack box, Player player) {
        NonNullList<ItemStack> contents = getContents(box);
        int slot = getBestFoodSlot(contents, player);
        return slot < 0 ? ItemStack.EMPTY : contents.get(slot);
    }

    // --- using it ---

    @Override
    //? if >=1.21.2 {
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        return tryUse(level, player, hand);
    }
    //?} else {
    /*public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return new InteractionResultHolder<>(tryUse(level, player, hand), player.getItemInHand(hand));
    }
    *///?}

    private InteractionResult tryUse(Level level, Player player, InteractionHand hand) {
        ItemStack box = player.getItemInHand(hand);
        if (player.isCrouching()) {
            if (!level.isClientSide()) {
                player.openMenu(new SimpleMenuProvider((id, inventory, opener) -> new FoodContainer(this, id, inventory, box, hand), box.getHoverName()));
            }
            return InteractionResult.SUCCESS;
        }
        if (getBestFood(box, player).isEmpty()) return InteractionResult.PASS;
        if (!player.canEat(false)) return InteractionResult.FAIL;
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack box, Level level, LivingEntity entity) {
        if (!(entity instanceof Player player)) return box;
        NonNullList<ItemStack> contents = getContents(box);
        int slot = getBestFoodSlot(contents, player);
        if (slot < 0) return box;
        InteractionHand hand = player.getUsedItemHand();
        ItemStack stack = contents.get(slot);
        ItemStack food = stack.copyWithCount(1);
        ItemStack before = food.copy();
        ItemStack left = food.finishUsingItem(level, player);
        // Some foods look for themselves in the player's hand, and take or replace what is there: our box.
        if (box.isEmpty()) box.setCount(1);
        if (player.getItemInHand(hand) != box) {
            ItemStack other = player.getItemInHand(hand);
            player.setItemInHand(hand, box);
            if (!level.isClientSide()) Game.give(player, other);
        }
        if (!(player instanceof ServerPlayer eater)) return box;

        left = Platform.get().finishedEating(eater, before, left);
        if (left.isEmpty()) {
            stack.shrink(1);
        } else if (!ItemStack.matches(left, before)) {
            if (stack.getCount() == 1 && left.getItem() == before.getItem()) {
                // it can be eaten from again
                contents.set(slot, left);
            } else {
                stack.shrink(1);
                Game.give(player, left);
            }
        }
        setContents(box, contents);
        return box;
    }
}
