package io.github.soldierdonkey2.winterheart_butchery_fixes.mixin;

import io.github.soldierdonkey2.winterheart_butchery_fixes.CatBleeds;
import net.mcreator.butchery.procedures.CatcarcassbleedingProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fix 1: after a click on a cat carcass, start ticking it if it is bleeding and its block can't tick itself. */
@Mixin(value = CatcarcassbleedingProcedure.class, remap = false)
public abstract class CatBleedingMixin {
    @Inject(method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At("RETURN"))
    private static void winterheart$trackBleed(LevelAccessor level, double x, double y, double z, Entity entity,
                                              CallbackInfo ci) {
        if (level instanceof ServerLevel server) {
            CatBleeds.track(server, BlockPos.containing(x, y, z));
        }
    }
}
