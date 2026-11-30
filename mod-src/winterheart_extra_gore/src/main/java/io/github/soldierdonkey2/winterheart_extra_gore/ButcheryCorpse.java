package io.github.soldierdonkey2.winterheart_extra_gore;

import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static io.github.soldierdonkey2.winterheart_extra_gore.Part.*;

/**
 * Butchery's player corpse, known only by its IDs and block state properties. The stages come from
 * docs/features/carcass-butchering.md (Player corpse) and the arm and leg sides from watching the game.
 */
public final class ButcheryCorpse {
    /** Block and block entity type share this ID. */
    public static final ResourceLocation ID = new ResourceLocation("butchery", "playercorpse");

    /** The values of `blockstate` after each click on a lying corpse, and what that click removes. */
    private static final List<Stage> LYING = List.of(new Stage(11, HEAD), new Stage(12, RIGHT_ARM),
            new Stage(13, LEFT_ARM), new Stage(14, CHEST_SKIN), new Stage(15, HEART), new Stage(16, STOMACH),
            new Stage(17, LIVER), new Stage(19, INTESTINES), new Stage(18, TORSO));
    /** The same for a hanging corpse. */
    private static final List<Stage> HANGING = List.of(new Stage(2, HEAD), new Stage(3, RIGHT_ARM),
            new Stage(4, LEFT_ARM), new Stage(5, RIGHT_LEG), new Stage(6, LEFT_LEG), new Stage(7, CHEST_SKIN),
            new Stage(8, HEART), new Stage(9, STOMACH), new Stage(10, LIVER), new Stage(20, INTESTINES));

    private record Stage(int value, Part removed) {}

    private ButcheryCorpse() {}

    public static boolean isHanging(BlockState state) {
        int stage = stage(state);
        return stage >= 1 && stage <= 10 || stage == 20;
    }

    public static Direction facing(BlockState state) {
        return property(state, "facing") instanceof Direction direction ? direction : Direction.NORTH;
    }

    /** The parts Butchery's own fixed order has removed at this block state. */
    public static Set<Part> removedAtStage(BlockState state) {
        Set<Part> removed = EnumSet.noneOf(Part.class);
        int stage = stage(state);
        for (List<Stage> order : List.of(LYING, HANGING)) {
            Set<Part> sofar = EnumSet.noneOf(Part.class);
            for (Stage step : order) {
                sofar.add(step.removed());
                if (step.value() == stage) {
                    removed.addAll(sofar);
                }
            }
        }
        return removed;
    }

    public static boolean is(BlockEntity blockEntity) {
        return ID.equals(ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(blockEntity.getType()));
    }

    private static int stage(BlockState state) {
        return property(state, "blockstate") instanceof Integer value ? value : 0;
    }

    /** The value of a property of another mod's block, looked up by name; null if the block has none. */
    private static Object property(BlockState state, String name) {
        Property<?> property = state.getBlock().getStateDefinition().getProperty(name);
        return property == null ? null : state.getValue(property);
    }
}
