package io.github.soldierdonkey2.winterheart_extra_gore;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraftforge.common.util.INBTSerializable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * What is saved on one corpse: the parts already gone, and optionally a fixed order for the rest.
 * An unsaved state writes an empty tag, so clearing a corpse also clears it on clients.
 */
public final class CorpseState implements INBTSerializable<CompoundTag> {
    private static final String REMOVED = "removed";
    private static final String ORDER = "order";

    private boolean saved;
    private final Set<Part> removed = EnumSet.noneOf(Part.class);
    private final List<Part> order = new ArrayList<>();

    public boolean isSaved() {
        return saved;
    }

    public Set<Part> removed() {
        return removed;
    }

    public List<Part> order() {
        return order;
    }

    /** Sets the state. Parts already gone, and repeats, are dropped from the order. */
    void set(Collection<Part> parts, List<Part> fixedOrder) {
        List<Part> rest = fixedOrder.stream().distinct().toList(); // taken first: it may be our own list
        saved = true;
        removed.clear();
        removed.addAll(parts);
        Part.complete(removed);
        order.clear();
        rest.stream().filter(part -> !removed.contains(part)).forEach(order::add);
    }

    void clear() {
        saved = false;
        removed.clear();
        order.clear();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        if (saved) {
            tag.put(REMOVED, write(removed));
            if (!order.isEmpty()) {
                tag.put(ORDER, write(order));
            }
        }
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        clear();
        saved = tag.contains(REMOVED, Tag.TAG_LIST);
        read(tag.getList(REMOVED, Tag.TAG_STRING), removed);
        Part.complete(removed);
        read(tag.getList(ORDER, Tag.TAG_STRING), order);
    }

    private static ListTag write(Collection<Part> parts) {
        ListTag list = new ListTag();
        parts.forEach(part -> list.add(StringTag.valueOf(part.id())));
        return list;
    }

    private static void read(ListTag list, Collection<Part> into) {
        for (int i = 0; i < list.size(); i++) {
            String id = list.getString(i);
            Part.byId(id).ifPresentOrElse(into::add,
                    () -> WinterheartExtraGore.LOGGER.warn("[ExtraGore] unknown corpse part '{}' ignored", id));
        }
    }
}
