package io.github.soldierdonkey2.winterheart_tacz;

import io.github.soldierdonkey2.winterheart_tacz.client.ClientSetup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Winterheart: TACZ Compat: makes TACZ guns work in first person while First-person Model shows the body.
 * The behaviour is specified in docs/features/tacz-first-person.md.
 */
@Mod(WinterheartTacz.MOD_ID)
public class WinterheartTacz {
    public static final String MOD_ID = "winterheart_tacz";

    public WinterheartTacz() {
        // Only fired on a client, so client classes are never loaded on a server
        FMLJavaModLoadingContext.get().getModEventBus().addListener(ClientSetup::onClientSetup);
    }
}
