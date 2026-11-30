package io.github.soldierdonkey2.winterheart_extra_gore;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Temporary: sets a corpse's removed parts by command, until the dev item exists.
 * {@code /extragore set <pos> <part>...}, {@code /extragore set <pos> none}, {@code get} and {@code clear}.
 */
public final class TempCommands {
    private static final SimpleCommandExceptionType NOT_A_CORPSE =
            new SimpleCommandExceptionType(Component.literal("There is no player corpse there"));

    private TempCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("extragore").requires(source -> source.hasPermission(2))
                .then(Commands.literal("set").then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .then(Commands.argument("parts", StringArgumentType.greedyString())
                                .suggests((context, builder) -> SharedSuggestionProvider.suggest(
                                        Arrays.stream(Part.values()).map(Part::id),
                                        builder.createOffset(builder.getInput().lastIndexOf(' ') + 1)))
                                .executes(TempCommands::set))))
                .then(Commands.literal("get").then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .executes(context -> report(context, corpse(context)))))
                .then(Commands.literal("clear").then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .executes(context -> {
                            BlockEntity corpse = corpse(context);
                            CorpseStates.clear(corpse);
                            return report(context, corpse);
                        }))));
    }

    private static int set(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        BlockEntity corpse = corpse(context);
        Set<Part> removed = EnumSet.noneOf(Part.class);
        String text = StringArgumentType.getString(context, "parts").trim();
        if (!text.equals("none")) {
            for (String word : text.split("[ ,]+")) {
                var part = Part.byId(word);
                if (part.isEmpty()) {
                    context.getSource().sendFailure(Component.literal("Unknown part: " + word));
                    return 0;
                }
                removed.add(part.get());
            }
        }
        CorpseStates.set(corpse, removed, List.of());
        return report(context, corpse);
    }

    private static int report(CommandContext<CommandSourceStack> context, BlockEntity corpse) {
        if (corpse.isRemoved()) {
            context.getSource().sendSuccess(() -> Component.literal("Nothing left, corpse removed"), false);
            return 1;
        }
        boolean saved = corpse.getCapability(CorpseStates.CAPABILITY).map(CorpseState::isSaved).orElse(false);
        String removed = CorpseStates.removed(corpse).stream().map(Part::id).collect(Collectors.joining(" "));
        context.getSource().sendSuccess(() -> Component.literal((saved ? "Saved state" : "No saved state")
                + ", removed: " + (removed.isEmpty() ? "none" : removed)), false);
        return 1;
    }

    private static BlockEntity corpse(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        BlockEntity found = context.getSource().getLevel()
                .getBlockEntity(BlockPosArgument.getLoadedBlockPos(context, "pos"));
        if (found == null || !ButcheryCorpse.is(found)) {
            throw NOT_A_CORPSE.create();
        }
        return found;
    }
}
