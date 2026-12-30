package io.github.soldierdonkey2.carcasses;

import io.github.soldierdonkey2.carcasses.client.CarcassItemRenderer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

/** A carcass as an item. Its state is in {@code BlockEntityTag}, which vanilla copies to the block when placed. */
public class CarcassItem extends BlockItem {
    public CarcassItem(Block block, Properties properties) {
        super(block, properties);
    }

    /** Named after the species, e.g. {@code carcass.carcasses.cow}. */
    @Override
    public Component getName(ItemStack stack) {
        ResourceLocation species = CarcassState.of(stack).species();
        return Component.translatable("carcass." + species.getNamespace() + "." + species.getPath().replace('/', '.'));
    }

    /** Tells apart stacks that look alike but don't merge. */
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> lines, TooltipFlag flag) {
        CarcassState state = CarcassState.of(stack);
        if (state.drained()) {
            lines.add(Component.translatable("carcasses.tooltip.drained").withStyle(ChatFormatting.GRAY));
        }
        if (!state.removed().isEmpty()) {
            lines.add(Component.translatable("carcasses.tooltip.cut").withStyle(ChatFormatting.GRAY));
        }
    }

    /** Asked for very often, so it only reads the species. */
    @Override
    public int getMaxStackSize(ItemStack stack) {
        CompoundTag tag = getBlockEntityData(stack);
        Species species = SpeciesFiles.get(tag == null ? CarcassState.DEFAULT.species() : CarcassState.species(tag));
        return species == null ? super.getMaxStackSize(stack) : species.stackSize();
    }

    /** Runs before the support's own click, as Butchery's hook may answer every click itself. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return Hanging.use(stack, context);
    }

    /** Only called on the client. */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return CarcassItemRenderer.get();
            }
        });
    }
}
