package io.github.soldierdonkey2.carcasses;

import io.github.soldierdonkey2.carcasses.client.CarcassItemRenderer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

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

    /** Asked for very often, so it only reads the species. */
    @Override
    public int getMaxStackSize(ItemStack stack) {
        CompoundTag tag = getBlockEntityData(stack);
        Species species = SpeciesFiles.get(tag == null ? CarcassState.DEFAULT.species() : CarcassState.species(tag));
        return species == null ? super.getMaxStackSize(stack) : species.stackSize();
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
