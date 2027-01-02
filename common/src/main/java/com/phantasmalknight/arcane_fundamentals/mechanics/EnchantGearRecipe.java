package com.phantasmalknight.arcane_fundamentals.mechanics;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.phantasmalknight.arcane_fundamentals.registry.ModRecipes;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class EnchantGearRecipe extends CustomRecipe {

    public static final MapCodec<EnchantGearRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
            Enchantment.CODEC.fieldOf("enchantment").forGetter(r -> r.enchantment)
    ).apply(instance, EnchantGearRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantGearRecipe> STREAM_CODEC = StreamCodec.composite(
            ShapedRecipePattern.STREAM_CODEC, r -> r.pattern,
            Enchantment.STREAM_CODEC, r -> r.enchantment,
            EnchantGearRecipe::new
    );

    private final ShapedRecipePattern pattern;
    private final Holder<Enchantment> enchantment;

    public EnchantGearRecipe(ShapedRecipePattern pattern, Holder<Enchantment> enchantment) {
        this.pattern = pattern;
        this.enchantment = enchantment;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        if (input.width() != 3 || input.height() != 3) {
            return false;
        }
        ItemStack center = input.getItem(1, 1);
        if (center.isEmpty() || !this.enchantment.value().canEnchant(center)) {
            return false;
        }
        // Reject if the item already has this enchantment at Level 1 or higher
        if (EnchantmentHelper.getItemEnchantmentLevel(this.enchantment, center) >= 1) {
            return false;
        }
        // Reject if this enchantment is incompatible with an existing enchantment on the item
        ItemEnchantments existing = EnchantmentHelper.getEnchantmentsForCrafting(center);
        for (Holder<Enchantment> other : existing.keySet()) {
            if (!Enchantment.areCompatible(this.enchantment, other)) {
                return false;
            }
        }
        // Clear center slot (1, 1) on a temporary copy so ShapedRecipePattern sees ' ' as empty
        List<ItemStack> outerOnly = new ArrayList<>(9);
        for (int i = 0; i < 9; i++) {
            outerOnly.add(i == 4 ? ItemStack.EMPTY : input.getItem(i));
        }
        return this.pattern.matches(CraftingInput.of(3, 3, outerOnly));

    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack result = input.getItem(1, 1).copyWithCount(1);
        result.enchant(this.enchantment, 1);
        return result;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return ModRecipes.ENCHANT_GEAR_SERIALIZER;
    }
}
