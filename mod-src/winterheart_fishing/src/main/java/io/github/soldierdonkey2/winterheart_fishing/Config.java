package io.github.soldierdonkey2.winterheart_fishing;

import com.google.gson.Gson;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;

/**
 * Tuning from data/winterheart/fishing/config.json, re-read on /reload. The pack is single-player only, so the client reads
 * the same values as the integrated server.
 */
public final class Config {
    public static final ResourceLocation FILE = new ResourceLocation("winterheart", "fishing/config.json");

    public static final class Values {
        public double catchRadius = 2;
        public float intrigueChance = 0.33F;
        public double intrigueRadius = 3;
        public double intrigueDepth = 9;
        public float lureBonusMultiplier = 1.67F;
        public int intrigueRerollInterval = 40;
        public float intrigueRerollChanceMultiplier = 0.25F;
        public int minInterestTicks = 400;
        public int maxInterestTicks = 800;
        public int boredTicks = 600;
        public float intriguedFishWeight = 3;
        public int maxApproachTicks = 200;
        public double arrivalDistance = 1.5;
        public int minRelureTicks = 20;
        public int maxRelureTicks = 60;
        public boolean castCharging = true;
        public double minCastDistanceMultiplier = 0.25;
        public double maxCastDistanceMultiplier = 1.75;
        public boolean fishDropNoLoot = true;
        public boolean fishDropNoCarcass = true;
        /** Entity id to the item reeling that fish in gives: an item id and optional NBT, as in /give. Fish not listed give their loot table. */
        public Map<String, String> catchItems = Map.of();
        public boolean junkAndTreasure = false;
        public boolean allowFishingWithoutFish = false;
        public boolean protectReleasedFish = true;
        public boolean castBar = true;
        public boolean firstPersonAnimation = true;
        public boolean thirdPersonAnimation = true;

        /** catchItems as items. An entry that can't be read isn't here. */
        private final transient Map<String, ItemParser.ItemResult> catches = new HashMap<>();

        /** A new stack of what catchItems says for this fish, or null if it has no entry or a bad one. */
        @Nullable
        public ItemStack catchItem(ResourceLocation fish) {
            ItemParser.ItemResult item = catches.get(fish.toString());
            if (item == null) return null;
            ItemStack stack = new ItemStack(item.item());
            if (item.nbt() != null) stack.setTag(item.nbt().copy());     // or all catches would share one tag
            return stack;
        }

        private void readCatchItems() {
            catchItems.forEach((fish, text) -> {
                StringReader reader = new StringReader(String.valueOf(text));
                try {
                    ItemParser.ItemResult item = ItemParser.parseForItem(BuiltInRegistries.ITEM.asLookup(), reader);
                    if (reader.canRead()) throw CommandSyntaxException.BUILT_IN_EXCEPTIONS.dispatcherUnknownArgument().createWithContext(reader);
                    catches.put(fish, item);
                } catch (CommandSyntaxException e) {
                    WinterheartFishing.LOGGER.warn("[Fishing] catchItems: {} gives its loot table, as its entry \"{}\" can't be read: {}", fish, text, e.getMessage());
                }
            });
        }
    }

    private static volatile Values values = new Values();

    private Config() {}

    public static Values get() {
        return values;
    }

    public static final class Loader extends SimplePreparableReloadListener<Values> {
        @Override
        protected Values prepare(ResourceManager manager, ProfilerFiller profiler) {
            try (Reader reader = manager.getResourceOrThrow(FILE).openAsReader()) {
                Values read = new Gson().fromJson(reader, Values.class);
                read.readCatchItems();
                return read;
            } catch (Exception e) {
                WinterheartFishing.LOGGER.error("[Fishing] could not read {}: {} (keeping the current values)", FILE, e.toString());
                return null;
            }
        }

        @Override
        protected void apply(Values loaded, ResourceManager manager, ProfilerFiller profiler) {
            if (loaded == null) return;
            values = loaded;
            WinterheartFishing.LOGGER.info("[Fishing] config loaded");
        }
    }
}
