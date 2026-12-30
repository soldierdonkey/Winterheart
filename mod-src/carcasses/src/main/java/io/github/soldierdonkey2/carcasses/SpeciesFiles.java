package io.github.soldierdonkey2.carcasses;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Loads {@code data/<namespace>/carcasses/<path>.json}, the rules of species {@code <namespace>:<path>}, and again on
 * {@code /reload}. Players on a server get the files from it ({@link Network}).
 */
public final class SpeciesFiles extends SimpleJsonResourceReloadListener {
    private static volatile Map<ResourceLocation, Species> species = Map.of();
    /** The text of every file that loaded, to send to players. */
    private static volatile Map<ResourceLocation, String> sources = Map.of();

    SpeciesFiles() {
        super(new Gson(), "carcasses");
    }

    /** The rules of a species, or null if it has no file that works. Such a carcass only lies there. */
    public static Species get(ResourceLocation id) {
        return species.get(id);
    }

    /** Every species, in the order of their IDs. */
    public static Collection<Species> all() {
        return species.values();
    }

    static Map<ResourceLocation, String> sources() {
        return sources;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources,
            ProfilerFiller profiler) {
        load(files);
    }

    /** On a player's side: takes over the files a server sent. */
    static void receive(Map<ResourceLocation, String> files) {
        Map<ResourceLocation, JsonElement> parsed = new HashMap<>();
        files.forEach((id, text) -> parsed.put(id, JsonParser.parseString(text)));
        load(parsed);
    }

    private static void load(Map<ResourceLocation, JsonElement> files) {
        Map<ResourceLocation, Species> loaded = new TreeMap<>();
        Map<ResourceLocation, String> texts = new HashMap<>();
        files.forEach((id, json) -> {
            try {
                loaded.put(id, Species.parse(id, GsonHelper.convertToJsonObject(json, "species")));
                texts.put(id, json.toString());
            } catch (RuntimeException e) { // whatever is wrong with one file, the other species still load
                Carcasses.LOGGER.error("[Carcasses] species {} skipped: {}", id, e.getMessage());
            }
        });
        species = Collections.unmodifiableMap(loaded);
        sources = Map.copyOf(texts);
        Carcasses.LOGGER.info("[Carcasses] loaded {} species", loaded.size());
    }
}
