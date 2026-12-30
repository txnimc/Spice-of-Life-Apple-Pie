package com.tarinoita.solsweetpotato.integration;

import com.tarinoita.solsweetpotato.SOLSweetPotato;
import com.tarinoita.solsweetpotato.platform.Platform;
import java.lang.reflect.Method;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Asks Origins (its library Apoli) whether a player's powers keep them from eating a food, so that a lunchbox leaves
 * that one alone. By name, because every version of it has its classes somewhere else.
 */
public final class Origins {
    private interface Check {
        boolean prevents(Entity entity, ItemStack stack) throws ReflectiveOperationException;
    }

    private static Check check;

    private Origins() {
    }

    public static boolean prevents(Player player, ItemStack food) {
        if (check == null) check = find();
        try {
            return check.prevents(player, food);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            SOLSweetPotato.LOGGER.warn("Can't ask Origins about foods any more, lunchboxes ignore diets now", e);
            check = (entity, stack) -> false;
            return false;
        }
    }

    private static Check find() {
        if (Platform.get().isModLoaded("apoli")) {
            try {
                if (Platform.get().loader().equals("fabric")) return fabric();
                Method method = Class.forName("io.github.edwinmindcraft.apoli.common.power.PreventItemActionPower").getMethod("isUsagePrevented", Entity.class, ItemStack.class);
                return (entity, stack) -> (Boolean) method.invoke(null, entity, stack);
            } catch (ReflectiveOperationException | LinkageError e) {
                SOLSweetPotato.LOGGER.warn("This version of Origins isn't known, lunchboxes ignore diets: {}", e.toString());
            }
        }
        return (entity, stack) -> false;
    }

    private static Check fabric() throws ReflectiveOperationException {
        Class<?> holder = Class.forName("io.github.apace100.apoli.component.PowerHolderComponent");
        Class<?> power;
        Method has;
        try {
            power = Class.forName("io.github.apace100.apoli.power.type.PreventItemUsePowerType");
            has = holder.getMethod("hasPowerType", Entity.class, Class.class, Predicate.class);
        } catch (ClassNotFoundException e) {
            power = Class.forName("io.github.apace100.apoli.power.PreventItemUsePower");
            has = holder.getMethod("hasPower", Entity.class, Class.class, Predicate.class);
        }
        Method prevents = power.getMethod("doesPrevent", ItemStack.class);
        Class<?> type = power;
        Method ask = has;
        return (entity, stack) -> {
            Predicate<Object> predicate = found -> {
                try {
                    return (Boolean) prevents.invoke(found, stack);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            };
            return (Boolean) ask.invoke(null, entity, type, predicate);
        };
    }
}
