package com.tarinoita.solsweetpotato.util;

import com.tarinoita.solsweetpotato.SOLSweetPotato;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
//? if >=1.21 {
import net.minecraft.core.Holder;
//?}
//? if >=26.2 {
import net.minecraft.util.Prediction;
//?}

/** Calls that differ between game versions. */
public final class Game {
    private Game() {
    }

    // --- attributes ---

    //? if >=1.21.2 {
    private static @Nullable Holder<Attribute> attribute(Identifier id) {
        return BuiltInRegistries.ATTRIBUTE.get(id).orElse(null);
    }
    //?} else if >=1.21 {
    /*private static @Nullable Holder<Attribute> attribute(Identifier id) {
        return BuiltInRegistries.ATTRIBUTE.getHolder(id).orElse(null);
    }
    *///?} else {
    /*private static @Nullable Attribute attribute(Identifier id) {
        return BuiltInRegistries.ATTRIBUTE.getOptional(id).orElse(null);
    }
    *///?}

    /** Finds an attribute by its id in any version: "generic.max_health" became "max_health" in 1.21.2. */
    //? if >=1.21 {
    private static @Nullable Holder<Attribute> findAttribute(String name) {
    //?} else {
    /*private static @Nullable Attribute findAttribute(String name) {
    *///?}
        Identifier id = Identifier.tryParse(name);
        if (id == null) return null;
        var found = attribute(id);
        if (found != null) return found;
        String path = id.getPath();
        String bare = path.substring(path.lastIndexOf('.') + 1);
        for (String prefix : new String[] {"", "generic.", "player."}) {
            Identifier other = Identifier.tryParse(id.getNamespace() + ":" + prefix + bare);
            found = other == null ? null : attribute(other);
            if (found != null) return found;
        }
        return null;
    }

    public static @Nullable AttributeInstance attribute(LivingEntity entity, String name) {
        var attribute = findAttribute(name);
        return attribute == null ? null : entity.getAttribute(attribute);
    }

    /** Null when nothing registered it. */
    public static @Nullable Component attributeName(String name) {
        var attribute = findAttribute(name);
        if (attribute == null) return null;
        //? if >=1.21 {
        return Component.translatable(attribute.value().getDescriptionId());
        //?} else {
        /*return Component.translatable(attribute.getDescriptionId());
        *///?}
    }

    /** Sets our modifier with this name to {@code amount}, or takes it away when that is 0. It isn't saved with the player. */
    public static void setModifier(AttributeInstance attribute, String name, double amount) {
        //? if >=1.21 {
        Identifier id = SOLSweetPotato.resourceLocation(name);
        AttributeModifier old = attribute.getModifier(id);
        if (old == null ? amount == 0 : old.amount() == amount) return;
        if (old != null) attribute.removeModifier(id);
        if (amount != 0) attribute.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_VALUE));
        //?} else {
        /*UUID id = UUID.nameUUIDFromBytes((SOLSweetPotato.MOD_ID + ":" + name).getBytes(StandardCharsets.UTF_8));
        AttributeModifier old = attribute.getModifier(id);
        if (old == null ? amount == 0 : old.getAmount() == amount) return;
        if (old != null) attribute.removeModifier(id);
        if (amount != 0) attribute.addTransientModifier(new AttributeModifier(id, SOLSweetPotato.MOD_ID + ":" + name, amount, AttributeModifier.Operation.ADDITION));
        *///?}
    }

    /**
     * Up to 2.3 the benefits were saved with the player under a new random id each time. When the game crashed they
     * stayed for good, and added up. They can be told by their name, such as "generic.max_health_modifier_1.0".
     */
    public static void removeLeftovers(LivingEntity entity) {
        //? if <1.21 {
        /*for (Attribute attribute : BuiltInRegistries.ATTRIBUTE) {
            AttributeInstance instance = entity.getAttribute(attribute);
            if (instance == null) continue;
            for (AttributeModifier modifier : java.util.List.copyOf(instance.getModifiers())) {
                Matcher name = OLD_NAME.matcher(modifier.getName());
                if (!name.matches() || findAttribute(name.group(1)) != attribute) continue;
                instance.removeModifier(modifier.getId());
                SOLSweetPotato.LOGGER.info("Removed the leftover benefit {} from {}", modifier.getName(), entity.getScoreboardName());
            }
        }
        *///?}
    }

    private static final Pattern OLD_NAME = Pattern.compile("(.+)_modifier_-?[0-9][0-9.E-]*");

    // --- effects ---

    //? if >=1.21.2 {
    private static @Nullable Holder<MobEffect> findEffect(String name) {
        Identifier id = Identifier.tryParse(name);
        return id == null ? null : BuiltInRegistries.MOB_EFFECT.get(id).orElse(null);
    }
    //?} else if >=1.21 {
    /*private static @Nullable Holder<MobEffect> findEffect(String name) {
        Identifier id = Identifier.tryParse(name);
        return id == null ? null : BuiltInRegistries.MOB_EFFECT.getHolder(id).orElse(null);
    }
    *///?} else {
    /*private static @Nullable MobEffect findEffect(String name) {
        Identifier id = Identifier.tryParse(name);
        return id == null ? null : BuiltInRegistries.MOB_EFFECT.getOptional(id).orElse(null);
    }
    *///?}

    /** Null when nothing registered it. */
    public static @Nullable Component effectName(String name) {
        var effect = findEffect(name);
        if (effect == null) return null;
        //? if >=1.21 {
        return effect.value().getDisplayName();
        //?} else {
        /*return effect.getDisplayName();
        *///?}
    }

    /** Gives the effect for {@code ticks}, unless the player has it at least as strong for longer than {@code enough} ticks. */
    public static void keepEffect(Player player, String name, int amplifier, int ticks, int enough) {
        var effect = findEffect(name);
        if (effect == null) return;
        MobEffectInstance current = player.getEffect(effect);
        if (current != null && current.getAmplifier() >= amplifier && (current.isInfiniteDuration() || current.getDuration() > enough)) return;
        player.addEffect(new MobEffectInstance(effect, ticks, amplifier, false, false));
    }

    // --- players ---

    public static boolean inSurvival(ServerPlayer player) {
        return player.gameMode.isSurvival();
    }

    public static void give(Player player, ItemStack stack) {
        if (stack.isEmpty() || player.getInventory().add(stack)) return;
        //? if >=26.2 {
        player.drop(stack, false, Prediction.SERVER_ONLY);
        //?} else {
        /*player.drop(stack, false);
        *///?}
    }

    /** Above the hotbar. */
    public static void tell(Player player, Component message) {
        //? if >=26.1 {
        player.sendOverlayMessage(message);
        //?} else {
        /*player.displayClientMessage(message, true);
        *///?}
    }
}
