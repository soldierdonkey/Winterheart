package io.github.soldierdonkey2.winterheart_extra_gore;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The blood and noise of a cut, read from `data/winterheart_extra_gore/gore_effects/player.json` and again on
 * `/reload`. A sound or particle that doesn't exist, such as one of a mod that isn't installed, is left out.
 */
public final class EffectRules {
    public record Sound(SoundEvent event, float volume, float pitch) {}

    public record Spray(SimpleParticleType particle, int count, float spread, float speed) {}

    /** Each open wound drips with `chance` every `interval` ticks, for `ticks` after a cut. */
    public record Drip(SimpleParticleType particle, int ticks, int interval, float chance) {}

    public record Effects(List<Sound> sounds, List<Spray> spray, Optional<Drip> drip) {}

    private static final ResourceLocation PLAYER = new ResourceLocation(WinterheartExtraGore.MOD_ID, "player");
    private static volatile Effects player;

    private EffectRules() {}

    /** The effects of cutting a player corpse; empty if none loaded. */
    static Optional<Effects> player() {
        return Optional.ofNullable(player);
    }

    @SubscribeEvent
    public static void addListener(AddReloadListenerEvent event) {
        event.addListener(new Loader());
    }

    private static final class Loader extends SimpleJsonResourceReloadListener {
        private Loader() {
            super(new Gson(), "gore_effects");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources,
                ProfilerFiller profiler) {
            player = null;
            JsonElement file = files.get(PLAYER);
            if (file == null) {
                WinterheartExtraGore.LOGGER.error("[ExtraGore] no effects file {}, cuts add no blood", PLAYER);
                return;
            }
            try {
                Effects effects = parse(GsonHelper.convertToJsonObject(file, "effects"));
                player = effects;
                WinterheartExtraGore.LOGGER.info("[ExtraGore] loaded effects {}: {} sounds, {} sprays, {}", PLAYER,
                        effects.sounds().size(), effects.spray().size(),
                        effects.drip().map(drip -> "drips for " + drip.ticks() / 20 + " s").orElse("no drips"));
            } catch (RuntimeException e) {
                WinterheartExtraGore.LOGGER.error("[ExtraGore] bad effects file {}, cuts add no blood: {}", PLAYER,
                        e.getMessage());
            }
        }
    }

    private static Effects parse(JsonObject json) {
        List<Sound> sounds = new ArrayList<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(json, "cut_sounds")) {
            JsonObject sound = GsonHelper.convertToJsonObject(element, "sound");
            ResourceLocation id = new ResourceLocation(GsonHelper.getAsString(sound, "sound"));
            SoundEvent event = ForgeRegistries.SOUND_EVENTS.getValue(id);
            if (event == null || !ForgeRegistries.SOUND_EVENTS.containsKey(id)) {
                WinterheartExtraGore.LOGGER.warn("[ExtraGore] no sound {}, left out", id);
                continue;
            }
            sounds.add(new Sound(event, GsonHelper.getAsFloat(sound, "volume", 1),
                    GsonHelper.getAsFloat(sound, "pitch", 1)));
        }
        List<Spray> spray = new ArrayList<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(json, "cut_spray")) {
            JsonObject burst = GsonHelper.convertToJsonObject(element, "spray");
            particle(burst).ifPresent(particle -> spray.add(new Spray(particle,
                    GsonHelper.getAsInt(burst, "count"), GsonHelper.getAsFloat(burst, "spread", 0),
                    GsonHelper.getAsFloat(burst, "speed", 0))));
        }
        Optional<Drip> drip = Optional.empty();
        if (json.has("drip")) {
            JsonObject entry = GsonHelper.getAsJsonObject(json, "drip");
            int ticks = GsonHelper.getAsInt(entry, "seconds") * 20;
            int interval = GsonHelper.getAsInt(entry, "interval_ticks");
            float chance = GsonHelper.getAsFloat(entry, "chance", 1);
            if (interval < 1) {
                throw new IllegalArgumentException("drip interval_ticks must be at least 1");
            }
            drip = particle(entry).map(particle -> new Drip(particle, ticks, interval, chance));
        }
        return new Effects(List.copyOf(sounds), List.copyOf(spray), drip);
    }

    private static Optional<SimpleParticleType> particle(JsonObject json) {
        ResourceLocation id = new ResourceLocation(GsonHelper.getAsString(json, "particle"));
        if (ForgeRegistries.PARTICLE_TYPES.containsKey(id)
                && ForgeRegistries.PARTICLE_TYPES.getValue(id) instanceof SimpleParticleType particle) {
            return Optional.of(particle);
        }
        WinterheartExtraGore.LOGGER.warn("[ExtraGore] no particle {} without options, left out", id);
        return Optional.empty();
    }
}
