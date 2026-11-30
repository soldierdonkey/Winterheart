package io.github.soldierdonkey2.winterheart_butchery_fixes.mixin;

import io.github.soldierdonkey2.winterheart_butchery_fixes.SaltBasin;
import net.mcreator.butchery.procedures.BasinupdatetickProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fix 5: retries a salt check that failed. */
@Mixin(value = BasinupdatetickProcedure.class, remap = false)
public abstract class BasinTickMixin {
    @Inject(method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD"
            + "Lnet/minecraft/world/level/block/state/BlockState;)V", at = @At("RETURN"))
    private static void winterheart$retryCheck(LevelAccessor level, double x, double y, double z, BlockState before,
                                              CallbackInfo ci) {
        SaltBasin.rewindMissedCheck(level, BlockPos.containing(x, y, z));
    }
}
