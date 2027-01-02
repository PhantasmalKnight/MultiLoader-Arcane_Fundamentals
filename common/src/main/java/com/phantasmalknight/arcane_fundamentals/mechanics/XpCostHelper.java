package com.phantasmalknight.arcane_fundamentals.mechanics;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantable;

public final class XpCostHelper {

    private XpCostHelper() {}

    public static float getMaterialCostMultiplier(ItemStack stack) {
        Enchantable enchantable = stack.get(DataComponents.ENCHANTABLE);
        if (enchantable == null) {
            return 1.0f;
        }
        int value = enchantable.value();
        if (value >= 22) return 0.25f; // Gold (22 tools, 25 armor)
        if (value >= 16) return 0.70f; // Rose Gold (18)
        if (value == 15 && stack.has(DataComponents.DAMAGE_RESISTANT)) return 0.90f; // Netherite (15)
        if (value >= 12 && value <= 14 || value == 9) return 1.00f; // Iron (14/9), Copper (13), Chainmail (12)
        return 1.10f; // Diamond (10), Stone (5), Wood/Leather (15)
    }
    //Converts Anvil enchantment operations into flat XP modified by Material Affinity.
    public static int calculateFlatBookApplyCost(ItemStack targetGear, int rawVanillaLevelCost) {
        int baseFlatXp = Math.max(10, rawVanillaLevelCost * 25);
        return Math.max(1, Math.round(baseFlatXp * getMaterialCostMultiplier(targetGear)));
    }
    // Enchantment Table formula: (Base Enchantment Flat XP * Material Affinity Multiplier) + Standalone Catalyst Passive XP Cost
    public static int calculateTableEnchantCost(ItemStack targetGear, int baseEnchantFlatXp, int catalystPassiveXpCost) {
        int discountedEnchantXp = Math.max(1, Math.round(baseEnchantFlatXp * getMaterialCostMultiplier(targetGear)));
        return discountedEnchantXp + Math.max(0, catalystPassiveXpCost);
    }

    public static int getTotalPlayerXp(Player player) {
        int level = player.experienceLevel;
        int baseXpForLevel;
        if (level <= 16) {
            baseXpForLevel = level * level + 6 * level;
        } else if (level <= 31) {
            baseXpForLevel = (int) (2.5 * level * level - 40.5 * level + 360);
        } else {
            baseXpForLevel = (int) (4.5 * level * level - 162.5 * level + 2220);
        }
        return baseXpForLevel + Math.round(player.experienceProgress * player.getXpNeededForNextLevel());
    }

    public static int calculateTableEnchantCost(ItemStack gear, int baseFlatXp, int catalystPassiveXp, int bookshelves) {
        float materialMult = getMaterialCostMultiplier(gear);
        float shelfDiscount = 1.0f - (0.01f * Math.clamp(bookshelves, 0, 15));
        return Math.round(baseFlatXp * materialMult * shelfDiscount) + catalystPassiveXp;
    }


    public static void deductFlatXp(Player player, int flatXpCost) {
        if (!player.getAbilities().instabuild && flatXpCost > 0) {
            player.giveExperiencePoints(-flatXpCost);
        }
    }
}
