package com.tarinoita.solsweetpotato.playtest;

import static ol1v3.comparator.api.Checks.registerWithArgument;
import static ol1v3.comparator.api.Checks.result;

import com.tarinoita.solsweetpotato.SOLSweetPotato;
import com.tarinoita.solsweetpotato.SOLSweetPotatoConfig;
import com.tarinoita.solsweetpotato.client.gui.FoodBookScreen;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainer;
import com.tarinoita.solsweetpotato.item.foodcontainer.FoodContainerItem;
import com.tarinoita.solsweetpotato.platform.Platform;
import com.tarinoita.solsweetpotato.tracking.FoodInstance;
import com.tarinoita.solsweetpotato.tracking.FoodList;
import com.tarinoita.solsweetpotato.tracking.FoodTracker;
import com.tarinoita.solsweetpotato.util.Game;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import ol1v3.comparator.api.CheckSet;
//? if >=1.21 {
import net.minecraft.world.item.crafting.CraftingInput;
//?}
//? if >=1.21.6 {
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
//?}

/** Checks that look at both sides: the server's food list and the copy the client shows. Items are written without "minecraft:". */
public final class Checks implements CheckSet {
    @Override
    public void register() {
        ol1v3.comparator.api.Checks.register("platform", () -> result(Platform.get() != null, "platform " + Platform.get().loader()));

        // --- the food list ---
        // java foods bread:1,apple:0    with how many meals ago, oldest first; or none
        registerWithArgument("foods", arg -> {
            String server = foods(FoodList.get(server())), client = foods(FoodList.CLIENT);
            return result(server.equals(arg.trim()) && client.equals(server), "server " + server + ", client " + client);
        });
        registerWithArgument("diversity", arg -> {
            double server = FoodList.get(server()).foodDiversity(), client = FoodList.CLIENT.foodDiversity();
            return result(near(server, arg) && near(client, arg), "server " + server + ", client " + client);
        });
        registerWithArgument("eat", arg -> onServer(player -> {
            for (String name : arg.trim().split(",")) FoodTracker.updateFoodList(stack(name).getItem(), player);
        }));
        // java eat_many 20    that many different foods, in the order of the registry
        registerWithArgument("eat_many", arg -> onServer(player -> {
            int left = Integer.parseInt(arg.trim());
            for (Item item : BuiltInRegistries.ITEM) {
                if (left == 0) break;
                if (com.tarinoita.solsweetpotato.util.Edible.of(new ItemStack(item), player) == null || item instanceof FoodContainerItem) continue;
                FoodTracker.updateFoodList(item, player);
                left--;
            }
        }));
        registerWithArgument("max_health", arg -> {
            float server = server().getMaxHealth(), client = client().getMaxHealth();
            return result(near(server, arg) && near(client, arg), "server " + server + ", client " + client);
        });
        // the default rules: a point at every threshold from 5 on
        registerWithArgument("hungrier_than", arg -> result(server().getFoodData().getFoodLevel() < Integer.parseInt(arg.trim()), "food level " + server().getFoodData().getFoodLevel()));
        ol1v3.comparator.api.Checks.register("health_benefits", () -> {
            double diversity = FoodList.get(server()).foodDiversity();
            long expected = 20 + SOLSweetPotatoConfig.getThresholds().stream().filter(threshold -> threshold >= 5 && threshold <= diversity).count();
            float server = server().getMaxHealth(), client = client().getMaxHealth();
            return result(expected > 22 && server == expected && client == server, "expected " + expected + " at " + diversity + ", server " + server + ", client " + client);
        });
        registerWithArgument("health", arg -> {
            float server = server().getHealth(), client = client().getHealth();
            return result(near(server, arg) && near(client, arg), "server " + server + ", client " + client);
        });
        registerWithArgument("modifiers", arg -> {
            int count = Game.attribute(server(), "generic.max_health").getModifiers().size();
            return result(count == Integer.parseInt(arg.trim()), "max health modifiers " + count);
        });
        // java complexity bread 1.2
        registerWithArgument("complexity", arg -> {
            String[] parts = arg.trim().split(" ");
            double value = FoodList.getComplexity(FoodInstance.of(stack(parts[0]), client()));
            return result(near(value, parts[1]), "complexity " + value);
        });
        ol1v3.comparator.api.Checks.register("from_the_end", () -> onServer(player -> {
            //? if >=1.21 {
            player.connection.player = player.level().getServer().getPlayerList().respawn(player, true, net.minecraft.world.entity.Entity.RemovalReason.CHANGED_DIMENSION);
            //?} else {
            /*player.connection.player = player.level().getServer().getPlayerList().respawn(player, true);
            *///?}
        }));

        // --- saves ---
        ol1v3.comparator.api.Checks.register("reload_player", () -> onServer(player -> reload(player, tag -> { })));
        // the player's whole save as 2.3 wrote it on Forge, with a benefit that a crash left behind
        ol1v3.comparator.api.Checks.register("load_old_save", () -> onServer(player -> {
            //? if <1.21 {
            /*Game.attribute(player, "generic.max_health").addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                "generic.max_health_modifier_1.0", 1, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION));
            *///?}
            reload(player, tag -> {
                CompoundTag list = new CompoundTag();
                ListTag foods = new ListTag();
                for (String name : List.of("minecraft:bread", "minecraft:cooked_beef", "gone:food")) {
                    CompoundTag food = new CompoundTag();
                    food.putString("food", name);
                    food.putFloat("lastEaten", foods.size());
                    foods.add(food);
                }
                list.put("foodList", foods);
                list.putInt("foodsEaten", 3);
                CompoundTag caps = new CompoundTag();
                caps.put("solapplepie:food", list);
                tag.remove(FoodList.SAVE_KEY);
                tag.put("ForgeCaps", caps);
            });
        }));
        // a lunchbox as 2.3 saved it, which was only on Forge
        ol1v3.comparator.api.Checks.register("old_lunchbox", () -> {
            //? if forge {
            /*try {
                ItemStack box = ItemStack.of(net.minecraft.nbt.TagParser.parseTag(
                    "{id:\"solapplepie:lunchbox\",Count:1b,ForgeCaps:{Parent:{Size:9,Items:[{Slot:2,id:\"minecraft:bread\",Count:3b},{Slot:4,id:\"minecraft:apple\",Count:1b}]}}}"));
                String before = inside(box), again = inside(ItemStack.of(box.save(new CompoundTag())));
                FoodContainerItem.setContents(box, NonNullList.withSize(9, ItemStack.EMPTY));
                String emptied = inside(ItemStack.of(box.save(new CompoundTag())));
                return result(before.equals("bread*3,apple*1") && again.equals(before) && emptied.equals("nothing"), before + ", saved again " + again + ", emptied " + emptied);
            } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                return result(false, e.toString());
            }
            *///?} else {
            return result(true, "only on Forge");
            //?}
        });

        // --- lunchboxes ---
        // java fill cooked_beef*3,mushroom_stew    into the box in the main hand
        registerWithArgument("fill", arg -> onServer(player -> {
            ItemStack box = player.getMainHandItem();
            NonNullList<ItemStack> contents = ((FoodContainerItem) box.getItem()).getContents(box);
            String[] foods = arg.trim().split(",");
            for (int i = 0; i < foods.length; i++) {
                String[] parts = foods[i].split("\\*");
                contents.set(i, stack(parts[0]).copyWithCount(parts.length > 1 ? Integer.parseInt(parts[1]) : 1));
            }
            FoodContainerItem.setContents(box, contents);
        }));
        // java inside cooked_beef*3    of the box in the main hand, on both sides
        registerWithArgument("inside", arg -> {
            String server = inside(server().getMainHandItem()), client = inside(client().getMainHandItem());
            return result(server.equals(arg.trim()) && client.equals(server), "server " + server + ", client " + client);
        });
        registerWithArgument("inside_offhand", arg -> {
            String server = inside(server().getOffhandItem()), client = inside(client().getOffhandItem());
            return result(server.equals(arg.trim()) && client.equals(server), "server " + server + ", client " + client);
        });
        registerWithArgument("best", arg -> {
            ItemStack box = client().getMainHandItem();
            String best = name(((FoodContainerItem) box.getItem()).getBestFood(box, client()));
            return result(best.equals(arg.trim()), best);
        });
        registerWithArgument("held", arg -> {
            String server = name(server().getMainHandItem()), client = name(client().getMainHandItem());
            return result(server.equals(arg.trim()) && client.equals(server), "server " + server + ", client " + client);
        });
        registerWithArgument("offhand", arg -> {
            String server = name(server().getOffhandItem()), client = name(client().getOffhandItem());
            return result(server.equals(arg.trim()) && client.equals(server), "server " + server + ", client " + client);
        });
        // java has bowl 1    in the whole inventory, on both sides
        registerWithArgument("has", arg -> {
            String[] parts = arg.trim().split(" ");
            Item item = stack(parts[0]).getItem();
            int server = server().getInventory().countItem(item), client = client().getInventory().countItem(item);
            return result(server == Integer.parseInt(parts[1]) && client == server, "server " + server + ", client " + client);
        });
        registerWithArgument("using", arg -> result(client().isUsingItem() == Boolean.parseBoolean(arg.trim()), "using " + client().isUsingItem()));
        // java click 0 0 PICKUP    in the open menu, with the number of the slot in the menu, like a mouse click
        registerWithArgument("click", arg -> {
            String[] parts = arg.trim().split(" ");
            Minecraft minecraft = Minecraft.getInstance();
            int id = client().containerMenu.containerId, slot = Integer.parseInt(parts[0]), button = Integer.parseInt(parts[1]);
            //? if >=26.1 {
            minecraft.gameMode.handleContainerInput(id, slot, button, ContainerInput.valueOf(parts[2]), client());
            //?} else {
            /*minecraft.gameMode.handleInventoryMouseClick(id, slot, button, ContainerInput.valueOf(parts[2]), client());
            *///?}
            return result(true, arg);
        });
        // like the escape key: the script step `close` only takes the screen away and leaves the menu open on the server
        ol1v3.comparator.api.Checks.register("close_menu", () -> {
            Minecraft.getInstance().player.closeContainer();
            return result(true, "closed");
        });
        // java craft lunchbox lunchbag    that recipe with a filled one in the middle: the result has the food
        registerWithArgument("craft", arg -> {
            String[] parts = arg.trim().split(" ");
            String[] crafted = {""};
            var done = onServer(player -> crafted[0] = craft(player, parts[0], parts[1]));
            return result(crafted[0].equals(parts[0] + " bread*2"), crafted[0] + ", " + (done == null ? "" : "done"));
        });
        registerWithArgument("menu_slots", arg -> result(client().containerMenu instanceof FoodContainer menu && menu.nslots == Integer.parseInt(arg.trim()),
            client().containerMenu.getClass().getSimpleName()));
        registerWithArgument("in_food_tab", arg -> {
            var tab = BuiltInRegistries.CREATIVE_MODE_TAB.getOptional(Identifier.tryParse("food_and_drinks")).orElseThrow();
            String ours = tab.getDisplayItems().stream().map(Checks::name).filter(name -> name.startsWith(SOLSweetPotato.MOD_ID)).collect(Collectors.joining(","));
            return result(ours.equals(arg.trim()), ours);
        });

        // java foods_match /.*beef.*:1,.*apple.*:0/    like foods, with a pattern
        registerWithArgument("foods_match", arg -> {
            String regex = arg.trim(), server = foods(FoodList.get(server())), client = foods(FoodList.CLIENT);
            return result(server.equals(client) && Pattern.compile(regex.substring(1, regex.length() - 1)).matcher(server).matches(), "server " + server + ", client " + client);
        });
        //? if forge {
        /*// java sandwich bread,apple,bread    Some Assembly Required's, in the main hand
        registerWithArgument("sandwich", arg -> onServer(player -> {
            List<ItemStack> parts = new ArrayList<>();
            for (String part : arg.trim().split(",")) parts.add(stack(part));
            ItemStack sandwich;
            try {
                sandwich = (ItemStack) Class.forName("someassemblyrequired.item.sandwich.SandwichItem").getMethod("of", List.class).invoke(null, parts);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sandwich);
        }));
        ol1v3.comparator.api.Checks.register("knocked_out", () -> result(server().isAlive() && server().getHealth() <= 1.01f, "health " + server().getHealth() + ", client " + client().getHealth()));
        *///?}

        // --- what the client shows ---
        // java tooltip /Lunch.*/    of the main hand's stack
        registerWithArgument("tooltip", arg -> {
            ItemStack stack = client().getMainHandItem();
            //? if >=1.21 {
            var lines = stack.getTooltipLines(Item.TooltipContext.of(Minecraft.getInstance().level), client(), net.minecraft.world.item.TooltipFlag.NORMAL);
            //?} else {
            /*var lines = stack.getTooltipLines(client(), net.minecraft.world.item.TooltipFlag.NORMAL);
            *///?}
            String text = lines.stream().map(Component::getString).collect(Collectors.joining(" | "));
            String regex = arg.trim();
            return result(Pattern.compile(regex.substring(1, regex.length() - 1)).matcher(text).find(), text);
        });
        registerWithArgument("page", arg -> {
            if (!(Minecraft.getInstance().gui.screen() instanceof FoodBookScreen book)) return result(false, "no food book");
            book.switchToPage(Integer.parseInt(arg.trim()) - 1);
            return result(book.getCurrentPageNumber() == Integer.parseInt(arg.trim()) - 1, "page " + (book.getCurrentPageNumber() + 1));
        });
        // java mouse -30 20    where the game thinks the mouse is, in GUI pixels from the middle of the window
        registerWithArgument("mouse", arg -> {
            String[] parts = arg.trim().split(" ");
            Minecraft minecraft = Minecraft.getInstance();
            var window = minecraft.getWindow();
            try {
                set(minecraft.mouseHandler, "xpos", (window.getGuiScaledWidth() / 2 + Integer.parseInt(parts[0]) + 0.5) * window.getScreenWidth() / window.getGuiScaledWidth());
                set(minecraft.mouseHandler, "ypos", (window.getGuiScaledHeight() / 2 + Integer.parseInt(parts[1]) + 0.5) * window.getScreenHeight() / window.getGuiScaledHeight());
                return result(true, arg);
            } catch (ReflectiveOperationException e) {
                return result(false, e.toString());
            }
        });
        // java config size 5    what the client knows of the rules
        registerWithArgument("config", arg -> {
            String[] parts = arg.trim().split(" ");
            String value = switch (parts[0]) {
                case "size" -> String.valueOf(SOLSweetPotatoConfig.size());
                case "thresholds" -> String.valueOf(SOLSweetPotatoConfig.getThresholds().size());
                case "benefits" -> String.valueOf(SOLSweetPotatoConfig.getBenefits().size());
                default -> throw new IllegalArgumentException(parts[0]);
            };
            return result(value.equals(parts[1]), value);
        });
        // java write_config [Miscellaneous] queueSize = 5    a whole new file in the world's serverconfig folder; / is a new line
        registerWithArgument("write_config", arg -> onServer(player -> {
            var file = configFile(player);
            try {
                java.nio.file.Files.createDirectories(file.getParent());
                java.nio.file.Files.writeString(file, arg.trim().replace(" / ", "\n"));
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        }));
        registerWithArgument("config_file", arg -> {
            String regex = arg.trim();
            try {
                String text = java.nio.file.Files.readString(configFile(server()));
                return result(Pattern.compile(regex.substring(1, regex.length() - 1)).matcher(text).find(), text.substring(0, Math.min(text.length(), 200)));
            } catch (java.io.IOException e) {
                return result(false, e.toString());
            }
        });
        ol1v3.comparator.api.Checks.register("remove_config", () -> onServer(player -> {
            try {
                java.nio.file.Files.deleteIfExists(configFile(player));
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
        }));
    }

    private static java.nio.file.Path configFile(ServerPlayer player) {
        return player.level().getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("serverconfig").resolve("solapplepie-server.toml");
    }

    private static String craft(ServerPlayer player, String result, String from) {
        ItemStack box = stack(from);
        NonNullList<ItemStack> contents = ((FoodContainerItem) box.getItem()).getContents(box);
        contents.set(0, new ItemStack(Items.BREAD, 2));
        FoodContainerItem.setContents(box, contents);
        ItemStack metal = new ItemStack(result.contains("golden") ? Items.GOLD_INGOT : Items.IRON_INGOT);
        List<ItemStack> grid = new ArrayList<>();
        for (char c : " A ABAAAA".toCharArray()) grid.add(c == 'A' ? metal.copy() : c == 'B' ? box : ItemStack.EMPTY);
        var server = player.level().getServer();
        //? if >=1.21 {
        CraftingInput input = CraftingInput.of(3, 3, grid);
        var recipe = server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, player.level()).orElse(null);
        if (recipe == null) return "no recipe";
        CraftingRecipe crafting = recipe.value();
        //? if >=26.1 {
        ItemStack made = crafting.assemble(input);
        //?} else {
        /*ItemStack made = crafting.assemble(input, player.level().registryAccess());
        *///?}
        //?} else {
        /*var input = new net.minecraft.world.inventory.TransientCraftingContainer(player.inventoryMenu, 3, 3);
        for (int i = 0; i < 9; i++) input.setItem(i, grid.get(i));
        CraftingRecipe crafting = server.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, player.level()).orElse(null);
        if (crafting == null) return "no recipe";
        ItemStack made = crafting.assemble(input, player.level().registryAccess());
        *///?}
        return name(made) + " " + inside(made);
    }

    private static void set(MouseHandler mouse, String field, double value) throws ReflectiveOperationException {
        Field position = MouseHandler.class.getDeclaredField(field);
        position.setAccessible(true);
        position.setDouble(mouse, value);
    }

    private static Player client() {
        return Minecraft.getInstance().player;
    }

    private static ServerPlayer server() {
        return Minecraft.getInstance().getSingleplayerServer().getPlayerList().getPlayers().get(0);
    }

    private static ol1v3.comparator.api.Checks.Result onServer(Consumer<ServerPlayer> action) {
        try {
            Minecraft.getInstance().getSingleplayerServer().submit(() -> action.accept(server())).get(10, java.util.concurrent.TimeUnit.SECONDS);
            return result(true, "done");
        } catch (Exception e) {
            SOLSweetPotato.LOGGER.error("Playtest step failed", e);
            return result(false, String.valueOf(e.getCause() == null ? e : e.getCause()));
        }
    }

    private static String foods(FoodList list) {
        String text = list.getData().stream().sorted(Map.Entry.<FoodInstance, Integer>comparingByValue().reversed())
            .map(entry -> name(new ItemStack(entry.getKey().item)) + (entry.getKey().ingredients.isEmpty() ? "" : "[" + entry.getKey().ingredients.replace(',', '+') + "]") + ":" + entry.getValue())
            .collect(Collectors.joining(","));
        return text.isEmpty() ? "none" : text;
    }

    private static String inside(ItemStack box) {
        if (!(box.getItem() instanceof FoodContainerItem item)) return "no box: " + name(box);
        String text = item.getContents(box).stream().filter(stack -> !stack.isEmpty()).map(stack -> name(stack) + "*" + stack.getCount()).collect(Collectors.joining(","));
        return text.isEmpty() ? "nothing" : text;
    }

    private static String name(ItemStack stack) {
        Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id.getNamespace().equals("minecraft") ? id.getPath() : id.toString();
    }

    private static ItemStack stack(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(Identifier.tryParse(name)).orElse(Items.AIR));
    }

    private static boolean near(double value, String expected) {
        return Math.abs(value - Double.parseDouble(expected.trim())) <= 0.011;
    }

    private static void reload(ServerPlayer player, Consumer<CompoundTag> change) {
        //? if >=1.21.6 {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, player.registryAccess());
        player.saveWithoutId(output);
        CompoundTag tag = output.buildResult();
        change.accept(tag);
        player.load(TagValueInput.create(ProblemReporter.DISCARDING, player.registryAccess(), tag));
        //?} else {
        /*CompoundTag tag = player.saveWithoutId(new CompoundTag());
        change.accept(tag);
        player.load(tag);
        *///?}
        com.tarinoita.solsweetpotato.api.SOLSweetPotatoAPI.syncFoodList(player);
    }
}
