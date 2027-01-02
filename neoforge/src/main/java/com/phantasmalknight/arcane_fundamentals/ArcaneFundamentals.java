package com.phantasmalknight.arcane_fundamentals;

import com.phantasmalknight.arcane_fundamentals.registry.ModItems;
import com.phantasmalknight.arcane_fundamentals.registry.ModRecipes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Constants.MOD_ID)
public class ArcaneFundamentals {

    public ArcaneFundamentals(IEventBus eventBus) {
        Constants.LOG.info("Initializing Arcane Fundamentals (NeoForge)");
        CommonClass.init();

        eventBus.addListener((BuildCreativeModeTabContentsEvent event) -> {
            if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
                ModItems.addToCreativeTab(event::accept);
            }
        });

        eventBus.addListener((RegisterEvent event) -> {
            event.register(Registries.ITEM, helper -> ModItems.registerAll(helper::register));
            event.register(Registries.RECIPE_SERIALIZER, helper -> ModRecipes.registerSerializers(helper::register));
        });

    }
}
