package io.github.soldierdonkey2.carcasses;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/**
 * What the data file of a species says: which animal leaves the carcass, what it replaces, and how it is hung, bled
 * and cut up. The format is in the README. Points are in pixels from the bottom centre of the block, for a carcass
 * facing north.
 */
public record Species(ResourceLocation id, Predicate<EntityType<?>> entity, Predicate<ItemStack> replaces,
        int stackSize, Map<CarcassPose, VoxelShape> hitboxes, Optional<Bleeding> bleeding,
        Map<CarcassPose, List<Cut>> cuts) {
    public static final int MIN_STACK = 8;
    public static final int MAX_STACK = 16;

    /** Bleeding out takes {@code ticks} once started with one of the tools. It drips from {@code wound}. */
    public record Bleeding(List<TagKey<Item>> tools, int ticks, Vec3 wound) {
        boolean isTool(ItemStack stack) {
            return tools.stream().anyMatch(stack::is);
        }
    }

    /** One click: the parts it takes, what must be gone first, its tools, and the loot table rolled once. */
    public record Cut(Set<String> parts, Set<String> after, List<TagKey<Item>> tools, ResourceLocation lootTable,
            Map<CarcassPose, Vec3> wounds) {
        boolean isPossible(Set<String> removed) {
            return !removed.containsAll(parts) && removed.containsAll(after);
        }

        boolean isTool(ItemStack stack) {
            return tools.stream().anyMatch(stack::is);
        }
    }

    boolean canHang() {
        return hitboxes.containsKey(CarcassPose.HANGING);
    }

    /** The cuts possible on a carcass that is missing {@code removed}. */
    List<Cut> possible(CarcassPose pose, Set<String> removed) {
        return cuts.get(pose).stream().filter(cut -> cut.isPossible(removed)).toList();
    }

    boolean isUsedUp(CarcassPose pose, Set<String> removed) {
        return cuts.get(pose).stream().allMatch(cut -> removed.containsAll(cut.parts()));
    }

    static Species parse(ResourceLocation id, JsonObject json) {
        Map<CarcassPose, Vec3> middles = new EnumMap<>(CarcassPose.class);
        Map<CarcassPose, VoxelShape> hitboxes = new EnumMap<>(CarcassPose.class);
        JsonObject sizes = GsonHelper.getAsJsonObject(json, "hitbox", new JsonObject());
        for (CarcassPose pose : CarcassPose.values()) {
            boolean lying = pose == CarcassPose.LYING;
            double[] size = lying ? new double[] {16, 12} : new double[] {16, 16};
            if (sizes.has(pose.getSerializedName())) {
                size = numbers(sizes, pose.getSerializedName(), 2);
            }
            double side = (16 - Mth.clamp(size[0], 1, 16)) / 2;
            double height = Mth.clamp(size[1], 1, 16);
            double bottom = lying ? 0 : 16 - height; // it hangs from the top of its block
            middles.put(pose, new Vec3(0, bottom + height / 2, 0));
            if (lying || sizes.has(pose.getSerializedName())) {
                hitboxes.put(pose, Block.box(side, bottom, side, 16 - side, bottom + height, 16 - side));
            }
        }
        if (json.has("bleeding") && !hitboxes.containsKey(CarcassPose.HANGING)) {
            throw new JsonParseException("bleeding needs a hanging hitbox, as only a hanging carcass bleeds");
        }
        List<Predicate<ItemStack>> replaces = new ArrayList<>();
        for (JsonElement item : GsonHelper.getAsJsonArray(json, "replaces", new JsonArray())) {
            Predicate<Item> matches = match(id, BuiltInRegistries.ITEM, GsonHelper.convertToString(item, "item"));
            replaces.add(stack -> matches.test(stack.getItem()));
        }
        return new Species(id, match(id, BuiltInRegistries.ENTITY_TYPE, GsonHelper.getAsString(json, "entity")),
                stack -> replaces.stream().anyMatch(item -> item.test(stack)), stackSize(id, json),
                Map.copyOf(hitboxes), bleeding(json, middles.get(CarcassPose.HANGING)), cuts(json, middles));
    }

    private static int stackSize(ResourceLocation id, JsonObject json) {
        int wanted = GsonHelper.getAsInt(json, "stack_size", MAX_STACK);
        int size = Mth.clamp(wanted, MIN_STACK, MAX_STACK);
        if (size != wanted) {
            Carcasses.LOGGER.warn("[Carcasses] {}: stack_size {} is not {} to {}, using {}", id, wanted, MIN_STACK,
                    MAX_STACK, size);
        }
        return size;
    }

    private static Optional<Bleeding> bleeding(JsonObject json, Vec3 middle) {
        if (!json.has("bleeding")) {
            return Optional.empty();
        }
        JsonObject bleeding = GsonHelper.getAsJsonObject(json, "bleeding");
        float seconds = GsonHelper.getAsFloat(bleeding, "seconds");
        if (seconds < 0) {
            throw new JsonParseException("bleeding: seconds is below 0");
        }
        return Optional.of(new Bleeding(toolTags(bleeding), Math.round(seconds * 20),
                point(bleeding, "wound", middle)));
    }

    private static Map<CarcassPose, List<Cut>> cuts(JsonObject json, Map<CarcassPose, Vec3> middles) {
        if (json.has("cuts") == json.has("lying")) {
            throw new JsonParseException("it needs either cuts, or lying and hanging");
        }
        String lyingKey = json.has("cuts") ? "cuts" : "lying";
        List<Cut> lying = cuts(json, lyingKey, middles);
        List<Cut> hanging = json.has("hanging") && !json.has("cuts") ? cuts(json, "hanging", middles) : lying;
        if (!parts(lying).equals(parts(hanging))) {
            throw new JsonParseException("lying and hanging don't name the same parts");
        }
        return Map.of(CarcassPose.LYING, lying, CarcassPose.HANGING, hanging);
    }

    private static List<Cut> cuts(JsonObject json, String key, Map<CarcassPose, Vec3> middles) {
        List<Cut> cuts = new ArrayList<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(json, key)) {
            JsonObject cut = GsonHelper.convertToJsonObject(element, "cut");
            JsonObject wound = GsonHelper.getAsJsonObject(cut, "wound", new JsonObject());
            Map<CarcassPose, Vec3> wounds = new EnumMap<>(CarcassPose.class);
            for (CarcassPose pose : CarcassPose.values()) {
                wounds.put(pose, point(wound, pose.getSerializedName(), middles.get(pose)));
            }
            cuts.add(new Cut(strings(GsonHelper.getAsJsonArray(cut, "parts")),
                    strings(GsonHelper.getAsJsonArray(cut, "after", new JsonArray())), toolTags(cut),
                    new ResourceLocation(GsonHelper.getAsString(cut, "loot_table")), Map.copyOf(wounds)));
        }
        check(key, cuts);
        return List.copyOf(cuts);
    }

    /** Every part must be in exactly one cut, and the cuts must be able to take the whole carcass apart. */
    private static void check(String key, List<Cut> cuts) {
        if (cuts.isEmpty()) {
            throw new JsonParseException(key + ": there are no cuts");
        }
        Set<String> known = new HashSet<>();
        for (Cut cut : cuts) {
            if (cut.parts().isEmpty()) {
                throw new JsonParseException(key + ": a cut takes no parts");
            }
            for (String part : cut.parts()) {
                if (!known.add(part)) {
                    throw new JsonParseException(key + ": " + part + " is in two cuts");
                }
            }
        }
        for (Cut cut : cuts) {
            for (String part : cut.after()) {
                if (!known.contains(part)) {
                    throw new JsonParseException(key + ": no cut takes " + part + ", which is in an after list");
                }
            }
        }
        Set<String> removed = new HashSet<>();
        boolean progress = true;
        while (progress) {
            progress = false;
            for (Cut cut : cuts) {
                if (cut.isPossible(removed)) {
                    removed.addAll(cut.parts());
                    progress = true;
                }
            }
        }
        if (!removed.equals(known)) {
            throw new JsonParseException(key + ": the after lists never let every part be cut");
        }
    }

    private static Set<String> parts(List<Cut> cuts) {
        Set<String> parts = new HashSet<>();
        cuts.stream().map(Cut::parts).forEach(parts::addAll);
        return parts;
    }

    private static Set<String> strings(JsonArray array) {
        Set<String> strings = new LinkedHashSet<>();
        array.forEach(element -> strings.add(GsonHelper.convertToString(element, "part")));
        return Set.copyOf(strings);
    }

    private static List<TagKey<Item>> toolTags(JsonObject json) {
        List<TagKey<Item>> tags = new ArrayList<>();
        for (JsonElement tag : GsonHelper.getAsJsonArray(json, "tool_tags")) {
            tags.add(TagKey.create(Registries.ITEM, new ResourceLocation(GsonHelper.convertToString(tag, "tag"))));
        }
        return List.copyOf(tags);
    }

    private static Vec3 point(JsonObject json, String key, Vec3 fallback) {
        if (!json.has(key)) {
            return fallback;
        }
        double[] point = numbers(json, key, 3);
        return new Vec3(point[0], point[1], point[2]);
    }

    private static double[] numbers(JsonObject json, String key, int count) {
        JsonArray array = GsonHelper.getAsJsonArray(json, key);
        if (array.size() != count) {
            throw new JsonParseException(key + " needs " + count + " numbers");
        }
        double[] numbers = new double[count];
        for (int i = 0; i < count; i++) {
            numbers[i] = GsonHelper.convertToDouble(array.get(i), key);
        }
        return numbers;
    }

    /** Matches an ID, or the entries of a {@code #tag}. */
    private static <T> Predicate<T> match(ResourceLocation species, Registry<T> registry, String name) {
        if (name.startsWith("#")) {
            TagKey<T> tag = TagKey.create(registry.key(), new ResourceLocation(name.substring(1)));
            return entry -> registry.wrapAsHolder(entry).is(tag);
        }
        ResourceLocation wanted = new ResourceLocation(name);
        if (!registry.containsKey(wanted)) {
            Carcasses.LOGGER.warn("[Carcasses] {}: there is no {} in {}", species, wanted,
                    registry.key().location());
        }
        return entry -> wanted.equals(registry.getKey(entry));
    }
}
