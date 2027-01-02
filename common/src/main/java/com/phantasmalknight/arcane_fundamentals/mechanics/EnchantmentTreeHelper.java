package com.phantasmalknight.arcane_fundamentals.mechanics;

import com.phantasmalknight.arcane_fundamentals.platform.Services;
import com.phantasmalknight.arcane_fundamentals.registry.ModItems;
import com.phantasmalknight.arcane_fundamentals.registry.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class EnchantmentTreeHelper {

    private EnchantmentTreeHelper() {}

    //Returns 1, 2, or 3 for valid Catalysts, or 0 if not a Catalyst.
    public static int getCatalystTier(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (stack.is(ModTags.Items.CATALYST_TIER_3)) return 3;
        if (stack.is(ModTags.Items.CATALYST_TIER_2)) return 2;
        if (stack.is(ModTags.Items.CATALYST_TIER_1)) return 1;
        return 0;
    }

    // Standalone passive XP cost added by the Catalyst (not discounted by Material Affinity).
    public static int getCatalystPassiveXp(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        // Tier 1
        if (stack.is(Items.LAPIS_LAZULI)) return 5;
        // Tier 2
        if (stack.is(Items.QUARTZ)) return 30;
        if (stack.is(Items.AMETHYST_SHARD)) return 15;
        if (stack.is(Items.BREEZE_ROD)) return 5;
        // Tier 3
        if (stack.is(Items.POPPED_CHORUS_FRUIT)) return 90;
        if (stack.is(Items.CRYING_OBSIDIAN)) return 75;
        if (stack.is(Items.PRISMARINE_CRYSTALS)) return 45;
        if (stack.is(Items.DRAGON_BREATH)) return 30;
        if (stack.is(Items.ECHO_SHARD)) return 25;
        if (stack.is(Items.NETHER_STAR)) {
            return Services.PLATFORM.isModLoaded("treasure_fundamentals") ? 40 : 10;
        }


        // Tag-driven fallback for third-party modded catalysts
        int tier = getCatalystTier(stack);
        if (tier == 1) return 10;
        if (tier == 2) return 20;
        if (tier == 3) return 40;
        return 0;
    }

    //Checks whether an enchantment belongs to any specialized Grimoire family.
    //Any enchantment not tagged in a Grimoire family automatically defaults to Innate!

    public static boolean isInnate(Holder<Enchantment> enchantment) {
        return enchantment.is(ModTags.Enchantments.INNATE) || (
                !enchantment.is(ModTags.Enchantments.MERCHANT)
                        && !enchantment.is(ModTags.Enchantments.AQUA)
                        && !enchantment.is(ModTags.Enchantments.NETHER)
                        && !enchantment.is(ModTags.Enchantments.MALEVOLENT)
                        && !enchantment.is(ModTags.Enchantments.VAULTED)
                        && !enchantment.is(ModTags.Enchantments.PRIMORDIAL)
        );
    }

    public static boolean isFamilyUnlocked(Holder<Enchantment> enchantment, Container grimoireRack) {
        if (isInnate(enchantment)) {
            return true;
        }
        for (int i = 0; i < grimoireRack.getContainerSize(); i++) {
            ItemStack slotStack = grimoireRack.getItem(i);
            if (slotStack.getItem() instanceof ModItems.GrimoireItem grimoire) {
                if (enchantment.is(grimoire.getFamilyTag())) {
                    return true;
                }
            }
        }
        return false;
    }

    public static int getRequiredCatalystTier(Holder<Enchantment> enchantment, int targetLevel) {
        int maxLevel = enchantment.value().getMaxLevel();
        if (maxLevel == 1) {
            if (enchantment.is(Enchantments.FLAME)) return 1;
            if (enchantment.is(Enchantments.AQUA_AFFINITY)) return 2;
            return 3; // Mending, Silk Touch, Infinity, Channeling, Multishot
        }

        if (maxLevel == 3 && targetLevel == 3 && isHighImpactTriple(enchantment)) {
            return 3; // Fortune III, Looting III, Swift Sneak III, Wind Burst III, etc.
        }
        if (targetLevel <= 1) return 1;
        if (targetLevel <= 3) return 2;
        return 3;
    }

    public static int getBaseStepFlatXp(Holder<Enchantment> enchantment, int targetLevel) {
        int maxLevel = enchantment.value().getMaxLevel();
        if (maxLevel == 1) {
            if (enchantment.is(Enchantments.MENDING)) return 250;
            if (enchantment.is(Enchantments.FLAME)) return 45;
            if (enchantment.is(Enchantments.AQUA_AFFINITY)) return 85;
            return 150;
        }

        if (maxLevel == 2) {
            return targetLevel == 1 ? 45 : 120;
        }
        if (maxLevel == 3 && isHighImpactTriple(enchantment)) {
            return switch (targetLevel) {
                case 1 -> 35;
                case 2 -> 90;
                default -> 180;
            };
        }
        return switch (targetLevel) {
            case 1 -> 30;
            case 2 -> 65;
            case 3 -> 110;
            case 4 -> 175;
            default -> 250;
        };
    }

    private static boolean isHighImpactTriple(Holder<Enchantment> enchantment) {
        return enchantment.is(Enchantments.FORTUNE)
                || enchantment.is(Enchantments.LOOTING)
                || enchantment.is(Enchantments.DEPTH_STRIDER)
                || enchantment.is(Enchantments.RESPIRATION)
                || enchantment.is(Enchantments.SOUL_SPEED)
                || enchantment.is(Enchantments.SWIFT_SNEAK)
                || enchantment.is(Enchantments.WIND_BURST)
                || enchantment.is(Enchantments.QUICK_CHARGE)
                || enchantment.is(Enchantments.LOYALTY)
                || enchantment.is(Enchantments.RIPTIDE);
    }

    public static boolean isCompatibleWithExisting(Holder<Enchantment> candidate, ItemStack gear) {
        ItemEnchantments existing = EnchantmentHelper.getEnchantmentsForCrafting(gear);
        for (Holder<Enchantment> other : existing.keySet()) {
            if (!other.equals(candidate) && !Enchantment.areCompatible(candidate, other)) {
                return false;
            }
        }
        return true;
    }
}
