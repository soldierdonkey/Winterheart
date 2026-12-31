package io.github.soldierdonkey2.winterheart.api;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.soldierdonkey2.winterheart.Winterheart;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.commands.SummonCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.behavior.AnimalMakeLove;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.projectile.ThrownEgg;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.WitherSkullBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingConversionEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * `/winterheart sanity on|off|query` and `/winterheart mob_spawns on|off|query` (op), to keep both out of a test. Not
 * saved: both are on whenever a world loads.
 * - Sanity off: the value is frozen and everything reads a sane player ({@link Sanity} and SanityCapMixin).
 * - Mob spawns off: no mob joins a world unless the tester made it or it existed before. The scripted spawner checks {@link #mobSpawns()}.
 */
public final class TestSwitches {
    /** Also read on the client thread. */
    private static volatile boolean sanity = true, mobSpawns = true;

    /**
     * The code a mob comes from when the tester made it (commands, spawn eggs, buckets, breeding, built golems), when it
     * comes out of a hive, or when it changes kind without the event that {@link #onConversion} needs. A husk posts that
     * event with the wrong kind.
     */
    private static final List<Class<?>> ALLOWED = List.of(SummonCommand.class, SpawnEggItem.class, DispenserBlock.class,
            MobBucketItem.class, BreedGoal.class, AnimalMakeLove.class, ThrownEgg.class, CarvedPumpkinBlock.class, WitherSkullBlock.class,
            BeehiveBlockEntity.class, MushroomCow.class, Tadpole.class, Skeleton.class, Husk.class);
    /** Mods that put back mobs they took out of the world: a carried mob, a rewind to a checkpoint. By name, as we don't depend on them. */
    private static final List<String> KEEPERS = List.of("tschipp.carryon.", "boomcow.minezero.");
    private static final StackWalker STACK = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    /** Mobs that were in the world while spawns were off. They may join again, for example through a portal. */
    private static final Set<UUID> known = new HashSet<>();
    /** The last mob that turned into another kind, and when. */
    private static EntityType<?> convertedTo;
    private static int convertedAt;

    private TestSwitches() {}

    public static boolean sanity() { return sanity; }

    public static boolean mobSpawns() { return mobSpawns; }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        sanity = mobSpawns = true;
        known.clear();
        convertedTo = null;
    }

    private static void setMobSpawns(MinecraftServer server, boolean on) {
        mobSpawns = on;
        if (on) known.clear();
        else for (ServerLevel level : server.getAllLevels())
            for (Entity e : level.getAllEntities()) if (e instanceof Mob) known.add(e.getUUID());
    }

    /** Fires for every entity that is added to a level, with or without a spawn type. First, so nothing logs a blocked mob. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (mobSpawns || event.getLevel().isClientSide || !(event.getEntity() instanceof Mob mob)) return;
        if (event.loadedFromDisk() || known.contains(mob.getUUID()) || converted(mob) || onShoulder(mob) || allowedCode()) {
            known.add(mob.getUUID());
            return;
        }
        event.setCanceled(true);
        Winterheart.LOGGER.info("[Test] Blocked {} at ({}, {}, {})", EntityType.getKey(mob.getType()), mob.getBlockX(), mob.getBlockY(), mob.getBlockZ());
    }

    /** The old mob goes either way, so blocking the new one would delete it. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onConversion(LivingConversionEvent.Pre event) {
        MinecraftServer server = event.getEntity().getServer();
        if (mobSpawns || server == null) return;
        convertedTo = event.getOutcome();
        convertedAt = server.getTickCount();
    }

    private static boolean converted(Mob mob) {
        return mob.getType() == convertedTo && mob.getServer() != null && mob.getServer().getTickCount() == convertedAt;
    }

    /** A parrot that hops off is still in the player's data while it joins, and lost if it can't. */
    private static boolean onShoulder(Mob mob) {
        return mob.level().players().stream().flatMap(p -> Stream.of(p.getShoulderEntityLeft(), p.getShoulderEntityRight()))
                .anyMatch(tag -> tag.hasUUID("UUID") && tag.getUUID("UUID").equals(mob.getUUID()));
    }

    /** Looks at the calling code, because a spawn type is missing or free to choose: `/summon` with NBT sets none. */
    private static boolean allowedCode() {
        return STACK.walk(frames -> frames.map(StackWalker.StackFrame::getDeclaringClass).anyMatch(c ->
                ALLOWED.stream().anyMatch(t -> t.isAssignableFrom(c)) || KEEPERS.stream().anyMatch(c.getName()::startsWith)));
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("winterheart").requires(s -> s.hasPermission(2))
                .then(onOff("sanity", "Sanity", " (value frozen; no drain, effects, stalkers or seppuku)",
                        TestSwitches::sanity, (source, on) -> sanity = on))
                .then(onOff("mob_spawns", "External mob spawns", " (only yours: /summon, spawn eggs, buckets, breeding, golems)",
                        TestSwitches::mobSpawns, (source, on) -> setMobSpawns(source.getServer(), on))));
    }

    /** `on` and `off` set the state, whatever it was. All three print it. */
    private static LiteralArgumentBuilder<CommandSourceStack> onOff(String literal, String name, String offNote, BooleanSupplier state, BiConsumer<CommandSourceStack, Boolean> setter) {
        Consumer<CommandSourceStack> tell = source -> {
            MutableComponent now = state.getAsBoolean() ? Component.literal("ON").withStyle(ChatFormatting.GREEN) : Component.literal("OFF" + offNote).withStyle(ChatFormatting.RED);
            source.sendSystemMessage(Component.literal("[Test] " + name + " ").withStyle(ChatFormatting.GRAY).append(now));
        };
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal(literal);
        for (String word : List.of("on", "off")) command.then(Commands.literal(word).executes(ctx -> {
            setter.accept(ctx.getSource(), word.equals("on"));
            tell.accept(ctx.getSource());
            return 1;
        }));
        return command.then(Commands.literal("query").executes(ctx -> { tell.accept(ctx.getSource()); return 1; }));
    }
}
