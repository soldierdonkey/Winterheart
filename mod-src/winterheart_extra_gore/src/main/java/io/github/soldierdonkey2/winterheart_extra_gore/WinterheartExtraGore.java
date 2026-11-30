package io.github.soldierdonkey2.winterheart_extra_gore;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/** Winterheart: Extra Gore: Butchery's player corpse, cut in a random order and drawn with what is left. */
@Mod(WinterheartExtraGore.MOD_ID)
public class WinterheartExtraGore {
    public static final String MOD_ID = "winterheart_extra_gore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public WinterheartExtraGore() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        modBus.addListener(CorpseStates::register);
        ModItems.register(modBus);
        Network.register();
        MinecraftForge.EVENT_BUS.register(CorpseStates.class);
        MinecraftForge.EVENT_BUS.register(CutRules.class);
        MinecraftForge.EVENT_BUS.register(Cutting.class);
        MinecraftForge.EVENT_BUS.register(EffectRules.class);
        MinecraftForge.EVENT_BUS.register(Effects.class);
    }
}
