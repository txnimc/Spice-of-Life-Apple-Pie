package com.tarinoita.solsweetpotato.util;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/** CompoundTag getters: since 1.21.5 they return optionals. */
public final class Nbt {
    private Nbt() {
    }

    public static int getInt(CompoundTag tag, String key) {
        //? if >=1.21.5 {
        return tag.getIntOr(key, 0);
        //?} else {
        /*return tag.getInt(key);
        *///?}
    }

    public static float getFloat(CompoundTag tag, String key) {
        //? if >=1.21.5 {
        return tag.getFloatOr(key, 0);
        //?} else {
        /*return tag.getFloat(key);
        *///?}
    }

    public static String getString(CompoundTag tag, String key) {
        //? if >=1.21.5 {
        return tag.getStringOr(key, "");
        //?} else {
        /*return tag.getString(key);
        *///?}
    }

    /** An empty tag when there is none. */
    public static CompoundTag getCompound(CompoundTag tag, String key) {
        return tag.get(key) instanceof CompoundTag compound ? compound : new CompoundTag();
    }

    /** The compounds in a list; none when there is no such list. */
    public static List<CompoundTag> getCompounds(CompoundTag tag, String key) {
        List<CompoundTag> compounds = new ArrayList<>();
        if (tag.get(key) instanceof ListTag list) for (Tag entry : list) if (entry instanceof CompoundTag compound) compounds.add(compound);
        return compounds;
    }

    /** Every text anywhere inside. */
    public static void eachString(Tag tag, Consumer<String> use) {
        if (tag instanceof CompoundTag compound) {
            //? if >=1.21.5 {
            for (String key : compound.keySet()) eachString(compound.get(key), use);
            //?} else {
            /*for (String key : compound.getAllKeys()) eachString(compound.get(key), use);
            *///?}
        } else if (tag instanceof ListTag list) {
            for (Tag entry : list) eachString(entry, use);
        } else if (tag instanceof StringTag string) {
            //? if >=1.21.5 {
            use.accept(string.value());
            //?} else {
            /*use.accept(string.getAsString());
            *///?}
        }
    }
}
