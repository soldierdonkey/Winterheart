package io.github.soldierdonkey2.winterheart_butchery_fixes.mixin;

import io.github.soldierdonkey2.winterheart_butchery_fixes.BlueAxolotl;
import net.mcreator.butchery.procedures.AxolotlcarcassOnTickUpdateProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fix 3: drains the blue axolotl carcass that Butchery's tick leaves fresh. */
@Mixin(value = AxolotlcarcassOnTickUpdateProcedure.class, remap = false)
public abstract class AxolotlTickMixin {
    @Inject(method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V", at = @At("RETURN"))
    private static void winterheart$drainBlue(LevelAccessor level, double x, double y, double z, CallbackInfo ci) {
        BlueAxolotl.drainIfBled(level, BlockPos.containing(x, y, z));
    }
}
