package io.github.soldierdonkey2.carcasses;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Sends the species files to players when they join and after {@code /reload}: the outline of a carcass, its stack size
 * and whether a click does anything are worked out on their side too.
 */
final class Network {
    private static final String VERSION = "1";
    private static final int MAX_FILE = 1 << 18;
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Carcasses.MOD_ID, "main"), () -> VERSION, VERSION::equals, VERSION::equals);

    private record SpeciesMessage(Map<ResourceLocation, String> files) {
        void write(FriendlyByteBuf buffer) {
            buffer.writeMap(files, FriendlyByteBuf::writeResourceLocation,
                    (out, text) -> out.writeUtf(text, MAX_FILE));
        }

        static SpeciesMessage read(FriendlyByteBuf buffer) {
            return new SpeciesMessage(buffer.readMap(FriendlyByteBuf::readResourceLocation,
                    in -> in.readUtf(MAX_FILE)));
        }

        void handle(Supplier<NetworkEvent.Context> context) {
            context.get().enqueueWork(() -> SpeciesFiles.receive(files));
            context.get().setPacketHandled(true);
        }
    }

    private Network() {}

    static void register() {
        CHANNEL.registerMessage(0, SpeciesMessage.class, SpeciesMessage::write, SpeciesMessage::read,
                SpeciesMessage::handle, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    static void sendSpecies(OnDatapackSyncEvent event) {
        for (ServerPlayer player : event.getPlayers()) {
            // In single player both sides read the same loaded files.
            if (!player.connection.connection.isMemoryConnection()) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new SpeciesMessage(SpeciesFiles.sources()));
            }
        }
    }
}
