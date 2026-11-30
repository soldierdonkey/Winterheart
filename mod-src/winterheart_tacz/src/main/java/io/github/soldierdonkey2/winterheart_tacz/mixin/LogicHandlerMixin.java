package io.github.soldierdonkey2.winterheart_tacz.mixin;

import io.github.soldierdonkey2.winterheart_tacz.client.DrawnGun;
import io.github.soldierdonkey2.winterheart_tacz.client.FirstPersonHooked;
import dev.tr7zw.firstperson.LogicHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * While a gun is drawn, answers First-person Model's three questions about hands itself, whatever its settings,
 * the held items, the view angle or swimming say.
 */
@Mixin(value = LogicHandler.class, remap = false)
public abstract class LogicHandlerMixin implements FirstPersonHooked {
    /** True keeps First-person Model from cancelling the first-person hand drawing, so TACZ's gun and arms show. */
    @Inject(method = "showVanillaHands(Lnet/minecraft/world/entity/LivingEntity;)Z", at = @At("HEAD"), cancellable = true)
    private void winterheart_tacz$showGun(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (DrawnGun.overrides(entity)) {
            cir.setReturnValue(true);
        }
    }

    /** True draws the body without its arms and held items. */
    @Inject(method = "hideArmsAndItems(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At("HEAD"), cancellable = true)
    private void winterheart_tacz$hideBodyArms(LivingEntity entity, ItemStack mainHand, ItemStack offHand,
                                               CallbackInfoReturnable<Boolean> cir) {
        if (DrawnGun.overrides(entity)) {
            cir.setReturnValue(true);
        }
    }

    /** False turns off dynamic mode's look-down behaviour, which would bring body arms back or lower the hands. */
    @Inject(method = "dynamicHandsEnabled(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At("HEAD"), cancellable = true)
    private void winterheart_tacz$noDynamicHands(LivingEntity entity, ItemStack mainHand, ItemStack offHand,
                                                 CallbackInfoReturnable<Boolean> cir) {
        if (DrawnGun.overrides(entity)) {
            cir.setReturnValue(false);
        }
    }
}
