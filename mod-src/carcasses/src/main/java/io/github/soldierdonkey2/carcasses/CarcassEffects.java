package io.github.soldierdonkey2.carcasses;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The noise and blood of hanging, bleeding and cutting, for every species. Read from
 * {@code data/carcasses/carcass_effects/default.json}, and again on {@code /reload}. A sound or particle that doesn't
 * exist, such as one of a mod that isn't installed, is left out.
 */
final class CarcassEffects {
    private record Sound(SoundEvent event, float volume, float pitch) {}

    private record Spray(ParticleOptions particle, int count, float spread, float speed) {}

    private record Drip(Spray spray, int interval, float chance) {}

    private record Effects(List<Sound> hangSounds, List<Sound> bleedSounds, List<Sound> cutSounds,
            List<Spray> cutSpray, Optional<Drip> bleedDrip) {}

    private static final ResourceLocation FILE = new ResourceLocation(Carcasses.MOD_ID, "default");
    private static final Effects NONE = new Effects(List.of(), List.of(), List.of(), List.of(), Optional.empty());
    private static volatile Effects effects = NONE;

    private CarcassEffects() {}

    static void hang(ServerLevel level, BlockPos pos) {
        play(level, pos, effects.hangSounds);
    }

    static void startBleeding(ServerLevel level, BlockPos pos) {
        play(level, pos, effects.bleedSounds);
    }

    /** Called every tick of a bleeding carcass. */
    static void drip(ServerLevel level, BlockPos pos, Vec3 wound) {
        effects.bleedDrip.ifPresent(drip -> {
            // Carcasses take turns, so they don't all drip on the same tick.
            if (Math.floorMod(level.getGameTime() + pos.hashCode(), drip.interval) == 0
                    && level.random.nextFloat() < drip.chance) {
                spray(level, wound, drip.spray);
            }
        });
    }

    static void cut(ServerLevel level, BlockPos pos, Vec3 wound) {
        play(level, pos, effects.cutSounds);
        effects.cutSpray.forEach(spray -> spray(level, wound, spray));
    }

    private static void play(ServerLevel level, BlockPos pos, List<Sound> sounds) {
        for (Sound sound : sounds) {
            float pitch = sound.pitch * (0.9F + 0.2F * level.random.nextFloat());
            level.playSound(null, pos, sound.event, SoundSource.BLOCKS, sound.volume, pitch);
        }
    }

    private static void spray(ServerLevel level, Vec3 at, Spray spray) {
        level.sendParticles(spray.particle, at.x, at.y, at.z, spray.count, spray.spread, spray.spread, spray.spread,
                spray.speed);
    }

    static final class Loader extends SimpleJsonResourceReloadListener {
        Loader() {
            super(new Gson(), "carcass_effects");
        }

        @Override
        protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources,
                ProfilerFiller profiler) {
            effects = NONE;
            try {
                effects = parse(GsonHelper.convertToJsonObject(files.get(FILE), "effects"));
                Carcasses.LOGGER.info("[Carcasses] loaded effects: {} sprays, {}", effects.cutSpray.size(),
                        effects.bleedDrip.isPresent() ? "drips" : "no drips");
            } catch (RuntimeException e) {
                Carcasses.LOGGER.error("[Carcasses] effects file {} skipped, so there is no blood or sound: {}", FILE,
                        e.getMessage());
            }
        }
    }

    private static Effects parse(JsonObject json) {
        List<Spray> sprays = new ArrayList<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(json, "cut_spray", new JsonArray())) {
            spray(GsonHelper.convertToJsonObject(element, "spray")).ifPresent(sprays::add);
        }
        Optional<Drip> drip = Optional.empty();
        if (json.has("bleed_drip")) {
            JsonObject entry = GsonHelper.getAsJsonObject(json, "bleed_drip");
            int interval = GsonHelper.getAsInt(entry, "interval_ticks");
            float chance = GsonHelper.getAsFloat(entry, "chance", 1);
            if (interval < 1) {
                throw new JsonParseException("bleed_drip: interval_ticks is below 1");
            }
            drip = spray(entry).map(spray -> new Drip(spray, interval, chance));
        }
        return new Effects(sounds(json, "hang_sounds"), sounds(json, "bleed_sounds"), sounds(json, "cut_sounds"),
                List.copyOf(sprays), drip);
    }

    private static List<Sound> sounds(JsonObject json, String key) {
        List<Sound> sounds = new ArrayList<>();
        for (JsonElement element : GsonHelper.getAsJsonArray(json, key, new JsonArray())) {
            JsonObject sound = GsonHelper.convertToJsonObject(element, "sound");
            ResourceLocation id = new ResourceLocation(GsonHelper.getAsString(sound, "sound"));
            BuiltInRegistries.SOUND_EVENT.getOptional(id).ifPresentOrElse(
                    event -> sounds.add(new Sound(event, GsonHelper.getAsFloat(sound, "volume", 1),
                            GsonHelper.getAsFloat(sound, "pitch", 1))),
                    () -> Carcasses.LOGGER.warn("[Carcasses] {}: no sound {}, left out", key, id));
        }
        return List.copyOf(sounds);
    }

    /** The particle is written as in the {@code /particle} command, so it can have options. */
    private static Optional<Spray> spray(JsonObject json) {
        String particle = GsonHelper.getAsString(json, "particle");
        try {
            return Optional.of(new Spray(ParticleArgument.readParticle(new StringReader(particle),
                    BuiltInRegistries.PARTICLE_TYPE.asLookup()), GsonHelper.getAsInt(json, "count", 1),
                    GsonHelper.getAsFloat(json, "spread", 0), GsonHelper.getAsFloat(json, "speed", 0)));
        } catch (CommandSyntaxException e) {
            Carcasses.LOGGER.warn("[Carcasses] particle {} left out: {}", particle, e.getMessage());
            return Optional.empty();
        }
    }
}
