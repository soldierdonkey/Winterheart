package io.github.soldierdonkey2.winterheart_extra_gore;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Which cuts a corpse allows, read from `data/winterheart_extra_gore/articulation/player.json` and again on
 * `/reload`. Each pose lists its cuts; a cut is possible once every part in its `after` list is gone.
 */
public final class CutRules {
    /**
     * One click: the parts it takes (whichever are left), what must be gone first, and the loot table rolled once for
     * each part taken. With no table the cut drops the owner's head.
     */
    public record Cut(List<Part> parts, Set<Part> after, ResourceLocation lootTable) {
        boolean isPossible(Set<Part> removed) {
            return !removed.containsAll(parts) && removed.containsAll(after);
        }
    }

    public record Corpse(List<TagKey<Item>> toolTags, List<Cut> lying, List<Cut> hanging) {
        boolean isTool(ItemStack stack) {
            return toolTags.stream().anyMatch(stack::is);
        }

        /** The cut that takes a part. */
        Cut cutOf(boolean isHanging, Part part) {
            return (isHanging ? hanging : lying).stream().filter(cut -> cut.parts().contains(part)).findFirst()
                    .orElseThrow(); // the rules were checked to cover every part
        }

        /** The cuts possible on a corpse that is missing `removed`. */
        List<Cut> possible(boolean isHanging, Set<Part> removed) {
            return (isHanging ? hanging : lying).stream().filter(cut -> cut.isPossible(removed)).toList();
        }
    }

    private static final ResourceLocation PLAYER = new ResourceLocation(WinterheartExtraGore.MOD_ID, "player");
    private static volatile Corpse player;

    private CutRules() {}

    /** The player corpse's rules; empty if none loaded, and then Butchery handles the clicks. */
    public static Optional<Corpse> player() {
        return Optional.ofNullable(player);
    }

    @SubscribeEvent
    public static void addListener(AddReloadListenerEvent event) {
        event.addListener(new Loader());
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        private Loader() {
            super(new Gson(), "articulation");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources,
                ProfilerFiller profiler) {
            player = null;
            JsonElement file = files.get(PLAYER);
            if (file == null) {
                WinterheartExtraGore.LOGGER.error("[ExtraGore] no articulation rules {}, Butchery handles the cuts",
                        PLAYER);
                return;
            }
            try {
                Corpse corpse = parse(GsonHelper.convertToJsonObject(file, "rules"));
                player = corpse;
                WinterheartExtraGore.LOGGER.info("[ExtraGore] loaded {}: {} lying cuts, {} hanging cuts", PLAYER,
                        corpse.lying().size(), corpse.hanging().size());
            } catch (RuntimeException e) {
                WinterheartExtraGore.LOGGER.error("[ExtraGore] bad articulation rules {}, Butchery handles the cuts: {}",
                        PLAYER, e.getMessage());
            }
        }
    }

    private static Corpse parse(JsonObject json) {
        List<TagKey<Item>> tools = new ArrayList<>();
        for (JsonElement tag : GsonHelper.getAsJsonArray(json, "tool_tags")) {
            tools.add(TagKey.create(Registries.ITEM, new ResourceLocation(GsonHelper.convertToString(tag, "tag"))));
        }
        return new Corpse(tools, cuts(json, "lying"), cuts(json, "hanging"));
    }

    private static List<Cut> cuts(JsonObject json, String pose) {
        List<Cut> cuts = new ArrayList<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(json, pose)) {
            JsonObject cut = GsonHelper.convertToJsonObject(element, "cut");
            boolean head = GsonHelper.getAsBoolean(cut, "owner_head", false);
            if (head == cut.has("loot_table")) {
                throw new IllegalArgumentException(pose + ": a cut needs either loot_table or owner_head");
            }
            cuts.add(new Cut(List.copyOf(parts(GsonHelper.getAsJsonArray(cut, "parts"))),
                    Set.copyOf(parts(GsonHelper.getAsJsonArray(cut, "after", new JsonArray()))),
                    head ? null : new ResourceLocation(GsonHelper.getAsString(cut, "loot_table"))));
        }
        check(pose, cuts);
        return List.copyOf(cuts);
    }

    private static List<Part> parts(JsonArray array) {
        List<Part> parts = new ArrayList<>();
        for (JsonElement element : array) {
            String id = GsonHelper.convertToString(element, "part");
            parts.add(Part.byId(id).orElseThrow(() -> new IllegalArgumentException("unknown part " + id)));
        }
        return parts;
    }

    /** Every part must be in exactly one cut, and the cuts must be able to take a whole corpse apart. */
    private static void check(String pose, List<Cut> cuts) {
        for (Part part : Part.values()) {
            long found = cuts.stream().flatMap(cut -> cut.parts().stream()).filter(part::equals).count();
            if (found != 1) {
                throw new IllegalArgumentException(pose + ": " + part.id() + " is in " + found + " cuts, not 1");
            }
        }
        Set<Part> removed = EnumSet.noneOf(Part.class);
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
        if (removed.size() != Part.values().length) {
            throw new IllegalArgumentException(pose + ": the order rules can never remove every part");
        }
    }
}
