package io.github.soldierdonkey2.winterheart_tacz.client;

import com.github.mcmodderanchor.simplebedrockmodel.v1.client.animation.IFPAnimationInstance;
import com.github.mcmodderanchor.simplebedrockmodel.v1.client.handler.FirstPersonRenderHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Fails the game load, naming the hook, if an update to a connected mod removed one. A mixin whose target class
 * is gone is otherwise skipped with only a log warning, and a missing method would only crash in game.
 */
public final class ClientSetup {
    private static final String LOGIC_HANDLER = "dev.tr7zw.firstperson.LogicHandler";

    private ClientSetup() {
    }

    public static void onClientSetup(FMLClientSetupEvent event) {
        MethodHandles.Lookup lookup = MethodHandles.publicLookup();
        try {
            // Loading the class applies the mixin, which throws if one of its target methods is gone
            if (!FirstPersonHooked.class.isAssignableFrom(Class.forName(LOGIC_HANDLER))) {
                throw new IllegalStateException("Mixin LogicHandlerMixin was not applied to " + LOGIC_HANDLER);
            }
            lookup.findStatic(FirstPersonRenderHandler.class, "getActiveAnimationInstance",
                    MethodType.methodType(IFPAnimationInstance.class));
            lookup.findVirtual(IFPAnimationInstance.class, "currentItem", MethodType.methodType(ItemStack.class));
            lookup.findVirtual(Class.forName("dev.tr7zw.firstperson.FirstPersonModelCore"), "isEnabled",
                    MethodType.methodType(boolean.class));
            Class.forName("com.tacz.guns.api.item.IGun");
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("A hook of Winterheart: TACZ Compat is missing: " + e, e);
        }
    }
}
