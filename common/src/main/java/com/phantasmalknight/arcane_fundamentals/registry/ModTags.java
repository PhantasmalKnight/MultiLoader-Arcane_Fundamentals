package com.phantasmalknight.arcane_fundamentals.registry;

import com.phantasmalknight.arcane_fundamentals.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;

public final class ModTags {

    private ModTags() {}

    public static final class Enchantments {
        public static final TagKey<Enchantment> INNATE = tag("family/innate");
        public static final TagKey<Enchantment> MERCHANT = tag("family/merchant");
        public static final TagKey<Enchantment> AQUA = tag("family/aqua");
        public static final TagKey<Enchantment> NETHER = tag("family/nether");
        public static final TagKey<Enchantment> MALEVOLENT = tag("family/malevolent");
        public static final TagKey<Enchantment> VAULTED = tag("family/vaulted");
        public static final TagKey<Enchantment> PRIMORDIAL = tag("family/primordial");


        private static TagKey<Enchantment> tag(String name) {
            return TagKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name));
        }
    }

    public static final class Items {
        public static final TagKey<Item> AUTO_ENCHANTED_GOLDEN_LOOT = tag("auto_enchanted_golden_loot");
        public static final TagKey<Item> CATALYST_TIER_1 = tag("catalysts/tier_1");
        public static final TagKey<Item> CATALYST_TIER_2 = tag("catalysts/tier_2");
        public static final TagKey<Item> CATALYST_TIER_3 = tag("catalysts/tier_3");
        public static final TagKey<Item> GRIMOIRES = tag("grimoires");



        private static TagKey<Item> tag(String name) {
            return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(Constants.MOD_ID, name));
        }
    }
}
