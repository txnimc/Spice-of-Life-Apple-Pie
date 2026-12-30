package com.tarinoita.solsweetpotato.item;

import com.tarinoita.solsweetpotato.SOLSweetPotato;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainer;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import toni.lib.utils.VersionUtils;

/** The items, and the menus of those that open. Each loader's entry says when they are registered. */
public final class SOLSweetPotatoItems {
    private static final ResourceKey<CreativeModeTab> FOOD_TAB = ResourceKey.create(Registries.CREATIVE_MODE_TAB, VersionUtils.resource("food_and_drinks"));
    private static final List<Item> ITEMS = new ArrayList<>();
    private static final List<FoodContainerItem> CONTAINERS = new ArrayList<>();

    private SOLSweetPotatoItems() {
    }

    public static void registerItems(BiConsumer<Identifier, Item> registry) {
        add(registry, "food_book", FoodBookItem::new);
        add(registry, "lunchbag", properties -> new FoodContainerItem(properties, 5));
        add(registry, "lunchbox", properties -> new FoodContainerItem(properties, 9));
        add(registry, "golden_lunchbox", properties -> new FoodContainerItem(properties, 14));
    }

    private static void add(BiConsumer<Identifier, Item> registry, String name, Function<Item.Properties, Item> create) {
        Identifier id = SOLSweetPotato.resourceLocation(name);
        Item.Properties properties = new Item.Properties();
        //? if >=1.21.2 {
        properties.setId(ResourceKey.create(Registries.ITEM, id));
        //?}
        Item item = create.apply(properties);
        registry.accept(id, item);
        ITEMS.add(item);
        if (item instanceof FoodContainerItem container) CONTAINERS.add(container);
    }

    /** After the items. The client learns from the type how many slots there are. */
    public static void registerMenus(BiConsumer<Identifier, MenuType<?>> registry) {
        for (FoodContainerItem container : CONTAINERS) {
            container.menu = new MenuType<>((id, inventory) -> new FoodContainer(container, id, inventory), FeatureFlags.VANILLA_SET);
            registry.accept(BuiltInRegistries.ITEM.getKey(container), container.menu);
        }
    }

    public static List<FoodContainerItem> containers() {
        return CONTAINERS;
    }

    /** What a creative tab gets from us. */
    public static void fillTab(CreativeModeTab tab, Consumer<ItemStack> output) {
        if (BuiltInRegistries.CREATIVE_MODE_TAB.getResourceKey(tab).filter(FOOD_TAB::equals).isEmpty()) return;
        for (Item item : ITEMS) output.accept(new ItemStack(item));
    }
}
