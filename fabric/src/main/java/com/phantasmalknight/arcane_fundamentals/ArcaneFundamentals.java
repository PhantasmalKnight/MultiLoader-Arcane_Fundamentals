package com.phantasmalknight.arcane_fundamentals;

import com.phantasmalknight.arcane_fundamentals.registry.ModItems;
import com.phantasmalknight.arcane_fundamentals.registry.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTabs;

public class ArcaneFundamentals implements ModInitializer {

    @Override
    public void onInitialize() {
        Constants.LOG.info("Initializing Arcane Fundamentals (Fabric)");
        CommonClass.init();
        ModItems.registerAll((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        ModRecipes.registerSerializers((id, serializer) -> Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id, serializer));


        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register(entries -> ModItems.addToCreativeTab(entries::accept));



    }


}
