package io.github.soldierdonkey2.winterheart_extra_gore;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** The dev item. It has no recipe and is in no loot table: it comes from the creative menu or `/give`. */
final class ModItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, WinterheartExtraGore.MOD_ID);
    private static final RegistryObject<Item> CORPSE_EDITOR = ITEMS.register("corpse_editor",
            () -> new CorpseEditorItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    private ModItems() {}

    static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        modBus.addListener(ModItems::addToTab);
    }

    private static void addToTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(CORPSE_EDITOR);
        }
    }
}
