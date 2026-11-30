package io.github.soldierdonkey2.winterheart_butchery_fixes;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

/**
 * Fixes for carcasses and the salt basin in Butchery 5.3.1. Most of the work is in the {@code mixin} package;
 * the only event handler ticks the cat carcasses, whose blocks never tick.
 */
@Mod(WinterheartButcheryFixes.MOD_ID)
public class WinterheartButcheryFixes {
    public static final String MOD_ID = "winterheart_butchery_fixes";

    public WinterheartButcheryFixes() {
        MinecraftForge.EVENT_BUS.addListener(CatBleeds::onLevelTick);
    }
}
