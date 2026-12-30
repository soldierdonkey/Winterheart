package io.github.soldierdonkey2.carcasses;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * What is saved on a carcass, in the world and as an item: the species, whether it has bled out, and the parts already
 * gone. A missing key means "not started". Part names nobody knows are kept, so data from a newer version survives.
 */
public record CarcassState(ResourceLocation species, boolean drained, Set<String> removed) {
    public static final CarcassState DEFAULT =
            new CarcassState(new ResourceLocation(Carcasses.MOD_ID, "cow"), false, Set.of());

    private static final String SPECIES = "Species";
    private static final String DRAINED = "Drained";
    private static final String REMOVED = "Removed";

    public CarcassState {
        removed = Collections.unmodifiableSet(new LinkedHashSet<>(removed));
    }

    public static CarcassState read(CompoundTag tag) {
        ResourceLocation species = tag.contains(SPECIES, Tag.TAG_STRING)
                ? ResourceLocation.tryParse(tag.getString(SPECIES)) : null;
        Set<String> removed = new LinkedHashSet<>();
        ListTag list = tag.getList(REMOVED, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            removed.add(list.getString(i));
        }
        return new CarcassState(species == null ? DEFAULT.species() : species, tag.getBoolean(DRAINED), removed);
    }

    public static CarcassState of(ItemStack stack) {
        CompoundTag tag = BlockItem.getBlockEntityData(stack);
        return tag == null ? DEFAULT : read(tag);
    }

    /** Leaves out what has not started, so that untouched carcasses stack however they were made. */
    public void write(CompoundTag tag) {
        tag.putString(SPECIES, species.toString());
        if (drained) {
            tag.putBoolean(DRAINED, true);
        }
        if (!removed.isEmpty()) {
            ListTag list = new ListTag();
            removed.forEach(part -> list.add(StringTag.valueOf(part)));
            tag.put(REMOVED, list);
        }
    }

    public ItemStack toItem() {
        ItemStack stack = new ItemStack(Carcasses.CARCASS_ITEM.get());
        CompoundTag tag = new CompoundTag();
        write(tag);
        BlockItem.setBlockEntityData(stack, Carcasses.CARCASS_ENTITY.get(), tag);
        return stack;
    }
}
