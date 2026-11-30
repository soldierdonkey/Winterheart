package io.github.soldierdonkey2.winterheart_extra_gore;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/** Winterheart: Extra Gore: redraws Butchery's player corpse from a saved set of removed parts. */
@Mod(WinterheartExtraGore.MOD_ID)
public class WinterheartExtraGore {
    public static final String MOD_ID = "winterheart_extra_gore";
    public static final Logger LOGGER = LogUtils.getLogger();

    public WinterheartExtraGore() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(CorpseStates::register);
        MinecraftForge.EVENT_BUS.register(CorpseStates.class);
        MinecraftForge.EVENT_BUS.register(TempCommands.class);
    }
}
