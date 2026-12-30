package io.github.soldierdonkey2.carcasses;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/** Carcasses: animals leave carcasses that are hung, bled and cut up for their meat. */
@Mod(Carcasses.MOD_ID)
public class Carcasses {
    public static final String MOD_ID = "carcasses";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Carcasses() {
        LOGGER.info("{} loaded", MOD_ID);
    }
}
