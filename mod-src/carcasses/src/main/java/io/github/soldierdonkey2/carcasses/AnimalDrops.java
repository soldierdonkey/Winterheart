package io.github.soldierdonkey2.carcasses;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingDropsEvent;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Puts a carcass among the drops of an animal, in place of the items its species replaces. */
final class AnimalDrops {
    private static final Set<List<?>> WARNED = new HashSet<>();

    private AnimalDrops() {}

    /** Runs after other mods have added their drops. Items already on the ground are never touched. */
    static void drops(LivingDropsEvent event) {
        LivingEntity animal = event.getEntity();
        Level level = animal.level();
        // The event comes for calves, and with mob loot turned off, too.
        if (level.isClientSide || animal.isBaby() || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) {
            return;
        }
        List<Species> matches = SpeciesFiles.all().stream()
                .filter(species -> species.entity().test(animal.getType())).toList();
        if (matches.isEmpty()) {
            return;
        }
        Species species = matches.get(0);
        if (matches.size() > 1 && WARNED.add(matches.stream().map(Species::id).toList())) {
            Carcasses.LOGGER.warn("[Carcasses] {} has {} species, using {}", animal.getType().getDescriptionId(),
                    matches.size(), species.id());
        }
        event.getDrops().removeIf(drop -> species.replaces().test(drop.getItem()));
        ItemEntity carcass = new ItemEntity(level, animal.getX(), animal.getY(), animal.getZ(),
                CarcassState.fresh(species.id()).toItem());
        carcass.setDefaultPickUpDelay();
        event.getDrops().add(carcass);
    }
}
