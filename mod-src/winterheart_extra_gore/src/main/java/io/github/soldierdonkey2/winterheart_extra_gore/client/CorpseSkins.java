package io.github.soldierdonkey2.winterheart_extra_gore.client;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.resources.SkinManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SkullBlockEntity;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** The skin of a corpse's owner, read from the block entity's `PlayerUUID` and `PlayerName`. */
final class CorpseSkins {
    record Skin(ResourceLocation texture, boolean slim) {}

    /** What an ownerless corpse looks like. */
    private static final Skin NOBODY =
            new Skin(new ResourceLocation("textures/entity/player/wide/steve.png"), false);
    /** How long an owner read from a block entity is trusted, as reading it serialises the whole block entity. */
    private static final long REREAD_MILLIS = 1000;

    private record Owner(UUID id, String name, long readAt) {}

    private static final Map<BlockEntity, Owner> OWNERS = new WeakHashMap<>();
    /** Profiles asked for from the session service; the value gains its skin textures when the answer arrives. */
    private static final Map<UUID, GameProfile> PROFILES = new HashMap<>();

    private CorpseSkins() {}

    static Skin of(BlockEntity corpse) {
        long now = Util.getMillis();
        Owner owner = OWNERS.get(corpse);
        if (owner == null || now - owner.readAt() > REREAD_MILLIS) {
            CompoundTag tag = corpse.saveWithoutMetadata();
            owner = new Owner(parse(tag.getString("PlayerUUID")), tag.getString("PlayerName"), now);
            OWNERS.put(corpse, owner);
        }
        return owner.id() == null ? NOBODY : skin(owner.id(), owner.name());
    }

    private static Skin skin(UUID id, String name) {
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        PlayerInfo online = connection == null ? null : connection.getPlayerInfo(id);
        if (online != null) {
            return new Skin(online.getSkinLocation(), "slim".equals(online.getModelName()));
        }
        GameProfile profile = PROFILES.get(id);
        if (profile == null) {
            profile = new GameProfile(id, name.isEmpty() ? null : name);
            PROFILES.put(id, profile);
            if (!name.isEmpty()) {
                SkullBlockEntity.updateGameprofile(profile,
                        filled -> Minecraft.getInstance().execute(() -> PROFILES.put(id, filled)));
            }
            profile = PROFILES.get(id);
        }
        SkinManager skins = Minecraft.getInstance().getSkinManager();
        MinecraftProfileTexture texture = skins.getInsecureSkinInformation(profile)
                .get(MinecraftProfileTexture.Type.SKIN);
        if (texture == null) {
            return new Skin(DefaultPlayerSkin.getDefaultSkin(id), "slim".equals(DefaultPlayerSkin.getSkinModelName(id)));
        }
        return new Skin(skins.registerTexture(texture, MinecraftProfileTexture.Type.SKIN),
                "slim".equals(texture.getMetadata("model")));
    }

    private static UUID parse(String text) {
        try {
            return text.isEmpty() ? null : UUID.fromString(text);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
