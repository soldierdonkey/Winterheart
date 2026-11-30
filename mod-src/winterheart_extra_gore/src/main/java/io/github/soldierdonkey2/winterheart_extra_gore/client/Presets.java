package io.github.soldierdonkey2.winterheart_extra_gore.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.soldierdonkey2.winterheart_extra_gore.Part;
import io.github.soldierdonkey2.winterheart_extra_gore.WinterheartExtraGore;
import net.minecraft.util.GsonHelper;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * The corpse editor's saved poses, kept on this installation in `config/winterheart_extra_gore/presets.json`. The file
 * is read each time the editor opens. A file that can't be read is left alone rather than overwritten.
 */
final class Presets {
    record Preset(String name, List<Part> removed, List<Part> order) {}

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final List<Preset> presets = new ArrayList<>();
    private boolean readable = true;

    private Presets() {}

    private static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve(WinterheartExtraGore.MOD_ID).resolve("presets.json");
    }

    static Presets load() {
        Presets loaded = new Presets();
        Path file = file();
        if (!Files.exists(file)) {
            return loaded;
        }
        try {
            JsonObject json = GsonHelper.parse(Files.readString(file, StandardCharsets.UTF_8));
            for (JsonElement element : GsonHelper.getAsJsonArray(json, "presets")) {
                JsonObject preset = GsonHelper.convertToJsonObject(element, "preset");
                loaded.presets.add(new Preset(GsonHelper.getAsString(preset, "name"),
                        parts(GsonHelper.getAsJsonArray(preset, "removed")),
                        parts(GsonHelper.getAsJsonArray(preset, "order", new JsonArray()))));
            }
        } catch (IOException | RuntimeException e) {
            WinterheartExtraGore.LOGGER.error("[ExtraGore] could not read {}: {}", file, e.getMessage());
            loaded.presets.clear();
            loaded.readable = false;
        }
        return loaded;
    }

    List<Preset> all() {
        return presets;
    }

    boolean readable() {
        return readable;
    }

    /** Adds a preset, replacing one of the same name, and saves. False if it couldn't be written. */
    boolean put(Preset preset) {
        for (int i = 0; i < presets.size(); i++) {
            if (presets.get(i).name().equals(preset.name())) {
                presets.set(i, preset);
                return save();
            }
        }
        presets.add(preset);
        return save();
    }

    boolean remove(Preset preset) {
        presets.remove(preset);
        return save();
    }

    private boolean save() {
        if (!readable) {
            return false;
        }
        JsonArray list = new JsonArray();
        for (Preset preset : presets) {
            JsonObject json = new JsonObject();
            json.addProperty("name", preset.name());
            json.add("removed", ids(preset.removed()));
            json.add("order", ids(preset.order()));
            list.add(json);
        }
        JsonObject root = new JsonObject();
        root.add("presets", list);
        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            Path written = file.resolveSibling("presets.json.tmp");
            Files.writeString(written, GSON.toJson(root), StandardCharsets.UTF_8);
            Files.move(written, file, StandardCopyOption.REPLACE_EXISTING);
            return true;
        } catch (IOException e) {
            WinterheartExtraGore.LOGGER.error("[ExtraGore] could not write {}: {}", file, e.getMessage());
            return false;
        }
    }

    private static List<Part> parts(JsonArray array) {
        List<Part> parts = new ArrayList<>();
        for (JsonElement element : array) {
            String id = GsonHelper.convertToString(element, "part");
            parts.add(Part.byId(id).orElseThrow(() -> new IllegalArgumentException("unknown part " + id)));
        }
        return parts;
    }

    private static JsonArray ids(List<Part> parts) {
        JsonArray array = new JsonArray();
        parts.forEach(part -> array.add(part.id()));
        return array;
    }
}
