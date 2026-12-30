package io.github.soldierdonkey2.carcasses;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

/**
 * Carcasses: animals leave carcasses that are hung, bled and cut up for their meat.
 *
 * <p>One block, item and block entity serve every species. Which animal it is, and what has been cut off, is saved
 * data ({@link CarcassState}), so a species can be added without registering anything.
 */
@Mod(Carcasses.MOD_ID)
public class Carcasses {
    public static final String MOD_ID = "carcasses";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MOD_ID);

    /**
     * Its shape depends on the species, so it can't be worked out ahead. The game then no longer sees that the block is
     * solid, and water would wash it away.
     */
    public static final RegistryObject<CarcassBlock> CARCASS = BLOCKS.register("carcass",
            () -> new CarcassBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED)
                    .strength(1, 10).sound(SoundType.HONEY_BLOCK).noOcclusion().noLootTable()
                    .dynamicShape().forceSolidOn()));
    public static final RegistryObject<CarcassItem> CARCASS_ITEM = ITEMS.register("carcass",
            () -> new CarcassItem(CARCASS.get(), new Item.Properties().stacksTo(16)));
    public static final RegistryObject<BlockEntityType<CarcassBlockEntity>> CARCASS_ENTITY = BLOCK_ENTITIES.register(
            "carcass", () -> BlockEntityType.Builder.of(CarcassBlockEntity::new, CARCASS.get()).build(null));

    public Carcasses() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        bus.addListener(Carcasses::addToTab);
        Network.register();
        MinecraftForge.EVENT_BUS.addListener(Carcasses::addReloadListeners);
        MinecraftForge.EVENT_BUS.addListener(Network::sendSpecies);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, AnimalDrops::drops);
        LOGGER.info("{} loaded", MOD_ID);
    }

    private static void addReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new SpeciesFiles());
        event.addListener(new CarcassEffects.Loader());
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            for (Species species : SpeciesFiles.all()) {
                CarcassState fresh = CarcassState.fresh(species.id());
                event.accept(fresh.toItem());
                if (species.bleeding().isPresent()) {
                    event.accept(fresh.withDrained().toItem());
                }
            }
        }
    }
}
