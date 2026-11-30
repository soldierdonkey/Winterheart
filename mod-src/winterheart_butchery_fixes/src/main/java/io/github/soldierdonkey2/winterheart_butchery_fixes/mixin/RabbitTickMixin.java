package io.github.soldierdonkey2.winterheart_butchery_fixes.mixin;

import io.github.soldierdonkey2.winterheart_butchery_fixes.Carcasses;
import net.mcreator.butchery.procedures.FillbloodgrateProcedure;
import net.mcreator.butchery.procedures.RabbitcarcassOnTickUpdateProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Fix 4: the rabbit transfers blood on every bleeding tick. Only let its five scheduled transfers through. */
@Mixin(value = RabbitcarcassOnTickUpdateProcedure.class, remap = false)
public abstract class RabbitTickMixin {
    @Redirect(method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V",
            at = @At(value = "INVOKE", target = "Lnet/mcreator/butchery/procedures/FillbloodgrateProcedure;"
                    + "execute(Lnet/minecraft/world/level/LevelAccessor;DDD)V"))
    private static void winterheart$fillOnSchedule(LevelAccessor level, double x, double y, double z) {
        BlockEntity entity = level.getBlockEntity(BlockPos.containing(x, y, z));
        if (entity == null) {
            return;
        }
        double timer = entity.getPersistentData().getDouble(Carcasses.TIMER);
        if (timer >= 45 && timer <= 225 && timer % 45 == 0) {
            FillbloodgrateProcedure.execute(level, x, y, z);
        }
    }
}
