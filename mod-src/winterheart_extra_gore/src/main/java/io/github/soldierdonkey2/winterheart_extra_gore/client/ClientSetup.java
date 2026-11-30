package io.github.soldierdonkey2.winterheart_extra_gore.client;

import io.github.soldierdonkey2.winterheart_extra_gore.ButcheryCorpse;
import io.github.soldierdonkey2.winterheart_extra_gore.WinterheartExtraGore;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Replaces the renderer of Butchery's player corpse. mods.toml loads this mod after Butchery, so ours wins. */
@Mod.EventBusSubscriber(modid = WinterheartExtraGore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public final class ClientSetup {
    private ClientSetup() {}

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        BlockEntityType<?> type = ForgeRegistries.BLOCK_ENTITY_TYPES.containsKey(ButcheryCorpse.ID)
                ? ForgeRegistries.BLOCK_ENTITY_TYPES.getValue(ButcheryCorpse.ID) : null;
        if (type == null) {
            WinterheartExtraGore.LOGGER.error("[ExtraGore] block entity {} not found, the corpse keeps Butchery's look",
                    ButcheryCorpse.ID);
            return;
        }
        event.registerBlockEntityRenderer((BlockEntityType<BlockEntity>) type, context -> new CorpseRenderer());
        WinterheartExtraGore.LOGGER.info("[ExtraGore] replaced the renderer of {}", ButcheryCorpse.ID);
    }
}
