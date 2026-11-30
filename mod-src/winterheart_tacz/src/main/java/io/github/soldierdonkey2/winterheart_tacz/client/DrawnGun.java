package io.github.soldierdonkey2.winterheart_tacz.client;

import com.github.mcmodderanchor.simplebedrockmodel.v1.client.animation.IFPAnimationInstance;
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.handler.FirstPersonRenderHandler;
import com.tacz.guns.api.item.IGun;
import dev.tr7zw.firstperson.FirstPersonModelCore;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

public final class DrawnGun {
    private DrawnGun() {
    }

    /**
     * Whether First-person Model is on and TACZ is drawing a gun as this entity's first-person main-hand item.
     * Follows the drawn item, not the held one, so it stays true until a put-away animation ends.
     */
    public static boolean overrides(LivingEntity entity) {
        if (entity == null || entity != Minecraft.getInstance().player || !FirstPersonModelCore.instance.isEnabled()) {
            return false;
        }
        IFPAnimationInstance drawn = FirstPersonRenderHandler.getActiveAnimationInstance();
        return drawn != null && drawn.currentItem().getItem() instanceof IGun;
    }
}
