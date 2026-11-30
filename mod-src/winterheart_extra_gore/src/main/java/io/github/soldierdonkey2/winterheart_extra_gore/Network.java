package io.github.soldierdonkey2.winterheart_extra_gore;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** The one message the mod sends: the corpse editor asking the server to set a corpse's state. */
public final class Network {
    private static final String VERSION = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(WinterheartExtraGore.MOD_ID, "main"), () -> VERSION, VERSION::equals,
            VERSION::equals);
    /** How far from a corpse a player may set it, in blocks. */
    private static final double REACH = 12;

    private record SetCorpse(BlockPos pos, List<Part> removed, List<Part> order) {
        void write(FriendlyByteBuf buffer) {
            buffer.writeBlockPos(pos);
            buffer.writeCollection(removed, FriendlyByteBuf::writeEnum);
            buffer.writeCollection(order, FriendlyByteBuf::writeEnum);
        }

        static SetCorpse read(FriendlyByteBuf buffer) {
            return new SetCorpse(buffer.readBlockPos(), buffer.readList(in -> in.readEnum(Part.class)),
                    buffer.readList(in -> in.readEnum(Part.class)));
        }

        void handle(Supplier<NetworkEvent.Context> context) {
            ServerPlayer player = context.get().getSender();
            context.get().enqueueWork(() -> apply(player, this));
            context.get().setPacketHandled(true);
        }
    }

    private Network() {}

    static void register() {
        CHANNEL.registerMessage(0, SetCorpse.class, SetCorpse::write, SetCorpse::read, SetCorpse::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    /** From the client: sets the corpse at `pos` to be missing `removed`, with the rest cut in `order`. */
    public static void setCorpse(BlockPos pos, List<Part> removed, List<Part> order) {
        CHANNEL.sendToServer(new SetCorpse(pos, removed, order));
    }

    private static void apply(ServerPlayer player, SetCorpse message) {
        if (player == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        BlockPos pos = message.pos();
        // The client only asks from creative mode, but it is not to be trusted.
        if (!player.isCreative() || !level.isLoaded(pos)
                || player.distanceToSqr(Vec3.atCenterOf(pos)) > REACH * REACH) {
            WinterheartExtraGore.LOGGER.warn("[ExtraGore] refused to let {} set the corpse at {}",
                    player.getGameProfile().getName(), pos.toShortString());
            return;
        }
        BlockEntity corpse = level.getBlockEntity(pos);
        if (corpse == null || !ButcheryCorpse.is(corpse)) {
            return;
        }
        Effects.stopDripping(level, pos);
        CorpseStates.set(corpse, message.removed(), message.order());
        WinterheartExtraGore.LOGGER.info("[ExtraGore] {} set the corpse at {}: removed {}, order {}",
                player.getGameProfile().getName(), pos.toShortString(), message.removed(), message.order());
    }
}
