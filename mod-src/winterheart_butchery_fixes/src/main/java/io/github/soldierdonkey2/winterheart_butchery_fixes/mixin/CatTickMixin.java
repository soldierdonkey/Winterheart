package io.github.soldierdonkey2.winterheart_butchery_fixes.mixin;

import io.github.soldierdonkey2.winterheart_butchery_fixes.Cats;
import net.mcreator.butchery.procedures.CatcarcassOnTickUpdateProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fix 6: marks a cat that has just finished bleeding as drained, so it can be butchered on the hook. */
@Mixin(value = CatcarcassOnTickUpdateProcedure.class, remap = false)
public abstract class CatTickMixin {
    @Inject(method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V", at = @At("RETURN"))
    private static void winterheart$markDrained(LevelAccessor level, double x, double y, double z, CallbackInfo ci) {
        Cats.markDrained(level, BlockPos.containing(x, y, z));
    }
}
