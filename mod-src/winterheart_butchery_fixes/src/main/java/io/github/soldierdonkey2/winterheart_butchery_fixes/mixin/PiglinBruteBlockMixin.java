package io.github.soldierdonkey2.winterheart_butchery_fixes.mixin;

import io.github.soldierdonkey2.winterheart_butchery_fixes.BruteBleeding;
import io.github.soldierdonkey2.winterheart_butchery_fixes.CarcassUse;
import net.mcreator.butchery.block.PiglinbrutecorpseBlock;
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
 * Fix 2: gives the piglin brute corpse a right-click. It does <em>not</em> run Butchery's bleeding procedure for the
 * brute, which also starts a delayed bleed beside the block tick: see {@link BruteBleeding}. The mixin extends
 * {@link Block} so that reobfuscation renames {@code use} to its runtime name.
 */
@Mixin(PiglinbrutecorpseBlock.class)
public abstract class PiglinBruteBlockMixin extends Block {
    private PiglinBruteBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        BruteBleeding.click(state, level, pos, player);
        CarcassUse.ensureTicking(level, pos, this);
        return InteractionResult.SUCCESS;
    }
}
