package com.tarinoita.solsweetpotato.tracking;

import com.tarinoita.solsweetpotato.util.Edible;
import com.tarinoita.solsweetpotato.util.Nbt;
import java.util.Objects;
import java.util.TreeSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
//? if >=1.21 {
import net.minecraft.nbt.NbtOps;
//?}

/**
 * A food as the diversity sees it: usually one item. Foods that players put together, such as the sandwiches of Some
 * Assembly Required, are all the same item, so what is in them tells them apart.
 */
public final class FoodInstance {
    public final Item item;
    /** The ids of the ingredients, in a fixed order; empty for ordinary foods. */
    public final String ingredients;
    /** What such a food is worth ({@link Edible#value}); not part of what makes it the same food. */
    public final double value;

    public FoodInstance(Item item) {
        this(item, "", 0);
    }

    public FoodInstance(Item item, String ingredients, double value) {
        this.item = item;
        this.ingredients = ingredients;
        this.value = value;
    }

    public static FoodInstance of(ItemStack stack, Player player) {
        Item item = stack.getItem();
        Edible food = Edible.of(stack, player);
        if (food != null && food.nutrition() > 0) {
            Edible plain = Edible.of(new ItemStack(item), player);
            // the item alone is worth nothing: it is all in this stack
            if (plain == null || plain.nutrition() == 0) {
                String ingredients = ingredients(stack, player);
                if (!ingredients.isEmpty()) return new FoodInstance(item, ingredients, food.value());
            }
        }
        return new FoodInstance(item);
    }

    private static String ingredients(ItemStack stack, Player player) {
        //? if >=1.21 {
        Tag tag = ItemStack.CODEC.encodeStart(player.level().registryAccess().createSerializationContext(NbtOps.INSTANCE), stack.copyWithCount(1)).result().orElse(null);
        //?} else {
        /*Tag tag = stack.getTag();
        *///?}
        if (tag == null) return "";
        TreeSet<String> ids = new TreeSet<>();
        Nbt.eachString(tag, text -> {
            Identifier id = text.indexOf(':') > 0 ? Identifier.tryParse(text) : null;
            if (id != null && BuiltInRegistries.ITEM.containsKey(id)) ids.add(text);
        });
        ids.remove(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        return String.join(",", ids);
    }

    /** The item with this id; null when its mod is gone. */
    public static @Nullable FoodInstance decode(String encoded) {
        Identifier id = Identifier.tryParse(encoded);
        return id == null ? null : BuiltInRegistries.ITEM.getOptional(id).map(FoodInstance::new).orElse(null);
    }

    public String encode() {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    @Override
    public int hashCode() {
        return Objects.hash(item, ingredients);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof FoodInstance other && item == other.item && ingredients.equals(other.ingredients);
    }

    public Item getItem() {
        return item;
    }

    @Override
    public String toString() {
        return ingredients.isEmpty() ? encode() : encode() + "[" + ingredients + "]";
    }
}
