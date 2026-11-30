package io.github.soldierdonkey2.winterheart_butchery_fixes.mixin;

import io.github.soldierdonkey2.winterheart_butchery_fixes.CarcassUse;
import net.mcreator.butchery.block.RegularBrownhorsecarcassBlock;
import net.mcreator.butchery.procedures.RegularbrownhorsecarcassbleedingProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Fix 2: gives the brown horse carcass the right-click that runs its bleeding procedure. The mixin extends
 * {@link Block} so that reobfuscation renames {@code use} to its runtime name.
 */
@Mixin(RegularBrownhorsecarcassBlock.class)
public abstract class BrownHorseBlockMixin extends Block {
    private BrownHorseBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        RegularbrownhorsecarcassbleedingProcedure.execute(level, pos.getX(), pos.getY(), pos.getZ(), player);
        CarcassUse.ensureTicking(level, pos, this);
        return InteractionResult.SUCCESS;
    }
}
