package io.github.soldierdonkey2.winterheart_extra_gore;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Blood on a cut: sounds and a spray from each wound, then drips from every open wound for a while. Which corpses are
 * dripping is only kept in memory, so a corpse that was posed or loaded from a structure never drips.
 */
public final class Effects {
    /** The game time each cut corpse stops dripping. */
    private static final Map<GlobalPos, Long> DRIPPING = new HashMap<>();
    /** How far a drip may start from the middle of its wound, in blocks. */
    private static final double DRIP_SPREAD = 0.06;

    private Effects() {}

    /** The effects of taking `parts` off the corpse at `pos`, whose block state was `corpse`. */
    static void cut(ServerLevel level, BlockPos pos, BlockState corpse, Collection<Part> parts) {
        EffectRules.player().ifPresent(effects -> {
            for (EffectRules.Sound sound : effects.sounds()) {
                float pitch = sound.pitch() * (0.9F + 0.2F * level.random.nextFloat());
                level.playSound(null, pos, sound.event(), SoundSource.NEUTRAL, sound.volume(), pitch);
            }
            parts.stream().map(part -> Wounds.of(pos, corpse, part)).distinct().forEach(wound -> {
                for (EffectRules.Spray spray : effects.spray()) {
                    level.sendParticles(spray.particle(), wound.x, wound.y, wound.z, spray.count(), spray.spread(),
                            spray.spread(), spray.spread(), spray.speed());
                }
            });
            effects.drip().ifPresent(drip -> DRIPPING.put(GlobalPos.of(level.dimension(), pos.immutable()),
                    level.getGameTime() + drip.ticks()));
        });
    }

    /** Posed corpses don't drip, even one that was just cut. */
    static void stopDripping(ServerLevel level, BlockPos pos) {
        DRIPPING.remove(GlobalPos.of(level.dimension(), pos));
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || DRIPPING.isEmpty()) {
            return;
        }
        EffectRules.Drip drip = EffectRules.player().flatMap(EffectRules.Effects::drip).orElse(null);
        long now = level.getGameTime();
        for (Iterator<Map.Entry<GlobalPos, Long>> entries = DRIPPING.entrySet().iterator(); entries.hasNext();) {
            Map.Entry<GlobalPos, Long> entry = entries.next();
            if (!entry.getKey().dimension().equals(level.dimension())) {
                continue;
            }
            if (drip == null || now >= entry.getValue()) {
                entries.remove();
                continue;
            }
            BlockPos pos = entry.getKey().pos();
            // Corpses take turns, so they don't all drip on the same tick.
            if (!level.isLoaded(pos) || Math.floorMod(now + pos.hashCode(), drip.interval()) != 0) {
                continue;
            }
            BlockEntity corpse = level.getBlockEntity(pos);
            if (corpse == null || !ButcheryCorpse.is(corpse)) {
                entries.remove();
                continue;
            }
            for (Vec3 wound : Wounds.open(pos, corpse.getBlockState(), CorpseStates.removed(corpse))) {
                if (level.random.nextFloat() < drip.chance()) {
                    level.sendParticles(drip.particle(), wound.x, wound.y, wound.z, 1, DRIP_SPREAD, DRIP_SPREAD,
                            DRIP_SPREAD, 0);
                }
            }
        }
    }

    /** Positions mean nothing in the next world. */
    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
        DRIPPING.clear();
    }
}
