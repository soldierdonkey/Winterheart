package io.github.soldierdonkey2.carcasses;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * What is saved on a carcass, in the world and as an item: the species, whether it has bled out, for how many ticks it
 * has been bleeding, and the parts already gone. A missing key means "not started". Part names nobody knows are kept,
 * so data from a newer version survives.
 */
public record CarcassState(ResourceLocation species, boolean drained, int bleed, Set<String> removed) {
    public static final CarcassState DEFAULT = fresh(new ResourceLocation(Carcasses.MOD_ID, "cow"));

    private static final String SPECIES = "Species";
    private static final String DRAINED = "Drained";
    private static final String BLEED = "Bleed";
    private static final String REMOVED = "Removed";

    public CarcassState {
        removed = Collections.unmodifiableSet(new LinkedHashSet<>(removed));
    }

    public static CarcassState fresh(ResourceLocation species) {
        return new CarcassState(species, false, 0, Set.of());
    }

    public CarcassState withBleed(int ticks) {
        return new CarcassState(species, drained, ticks, removed);
    }

    public CarcassState withDrained() {
        return new CarcassState(species, true, 0, removed);
    }

    public CarcassState withRemoved(Collection<String> parts) {
        return new CarcassState(species, drained, bleed, new LinkedHashSet<>(parts));
    }

    public static CarcassState read(CompoundTag tag) {
        Set<String> removed = new LinkedHashSet<>();
        ListTag list = tag.getList(REMOVED, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            removed.add(list.getString(i));
        }
        return new CarcassState(species(tag), tag.getBoolean(DRAINED),
                Math.max(0, tag.getInt(BLEED)), removed);
    }

    /** Only the species in saved data. */
    static ResourceLocation species(CompoundTag tag) {
        ResourceLocation species = tag.contains(SPECIES, Tag.TAG_STRING)
                ? ResourceLocation.tryParse(tag.getString(SPECIES)) : null;
        return species == null ? DEFAULT.species() : species;
    }

    public static CarcassState of(ItemStack stack) {
        CompoundTag tag = BlockItem.getBlockEntityData(stack);
        return tag == null ? DEFAULT : read(tag);
    }

    /**
     * Leaves out what has not started, but always writes the species: Forge ignores an update packet without data. The
     * parts are sorted, as items only stack when their lists are in the same order.
     */
    public void write(CompoundTag tag) {
        tag.putString(SPECIES, species.toString());
        if (drained) {
            tag.putBoolean(DRAINED, true);
        }
        if (bleed > 0) {
            tag.putInt(BLEED, bleed);
        }
        if (!removed.isEmpty()) {
            ListTag list = new ListTag();
            removed.stream().sorted().forEach(part -> list.add(StringTag.valueOf(part)));
            tag.put(REMOVED, list);
        }
    }

    /**
     * An untouched cow gets no tag, so that it stacks with one from a recipe, a loot table or a plain command. One
     * taken down while bleeding is untouched again.
     */
    public ItemStack toItem() {
        ItemStack stack = new ItemStack(Carcasses.CARCASS_ITEM.get());
        CarcassState saved = withBleed(0);
        if (saved.equals(DEFAULT)) {
            return stack;
        }
        CompoundTag tag = new CompoundTag();
        saved.write(tag);
        BlockItem.setBlockEntityData(stack, Carcasses.CARCASS_ENTITY.get(), tag);
        return stack;
    }
}
