package io.github.soldierdonkey2.winterheart.mixin;

import croissantnova.sanitydim.capability.Sanity;
import io.github.soldierdonkey2.winterheart.api.TestSwitches;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * `/winterheart sanity off`: everything in the Sanity Dimension mod, on the server and the client, reads and writes a
 * player's sanity through getSanity and setSanity. The stored value stays as it was.
 */
@Mixin(value = Sanity.class, remap = false)
public abstract class SanityCapMixin {
    @Shadow private float m_sanityVal;

    /** 0 is fully sane on the mod's scale. */
    @Inject(method = "getSanity()F", at = @At("HEAD"), cancellable = true)
    private void winterheart$readSane(CallbackInfoReturnable<Float> cir) {
        if (!TestSwitches.sanity()) cir.setReturnValue(0f);
    }

    @Inject(method = "setSanity(F)V", at = @At("HEAD"), cancellable = true)
    private void winterheart$keepValue(float value, CallbackInfo ci) {
        if (!TestSwitches.sanity()) ci.cancel();
    }

    /** Loading uses setSanity too, so a guest who joins now would start at 0 and be saved so. */
    @Inject(method = "deserializeNBT(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"))
    private void winterheart$loadValue(CompoundTag tag, CallbackInfo ci) {
        if (!TestSwitches.sanity()) m_sanityVal = Mth.clamp(tag.getFloat("sanity.sanity"), 0f, 1f);
    }
}
