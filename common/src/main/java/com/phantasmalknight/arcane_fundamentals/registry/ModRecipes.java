package com.phantasmalknight.arcane_fundamentals.registry;

import com.phantasmalknight.arcane_fundamentals.Constants;
import com.phantasmalknight.arcane_fundamentals.mechanics.EnchantGearRecipe;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeSerializer;

import java.util.function.BiConsumer;

public final class ModRecipes {

    private ModRecipes() {}

    public static final Identifier ENCHANT_GEAR_ID =
            Identifier.fromNamespaceAndPath(Constants.MOD_ID, "crafting_enchant_gear");

    public static final RecipeSerializer<EnchantGearRecipe> ENCHANT_GEAR_SERIALIZER =
            new RecipeSerializer<>(EnchantGearRecipe.CODEC, EnchantGearRecipe.STREAM_CODEC);

    public static void registerSerializers(BiConsumer<Identifier, RecipeSerializer<?>> registrar) {
        registrar.accept(ENCHANT_GEAR_ID, ENCHANT_GEAR_SERIALIZER);
    }
}
