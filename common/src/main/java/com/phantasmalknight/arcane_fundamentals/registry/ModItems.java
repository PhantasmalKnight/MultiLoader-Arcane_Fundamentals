package com.phantasmalknight.arcane_fundamentals.registry;

import com.phantasmalknight.arcane_fundamentals.Constants;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public final class ModItems {

    private ModItems() {}

    private static final Map<Identifier, Item> ITEMS = new LinkedHashMap<>();

    // Grimoires (Stack Size 1, linked directly to their Enchantment Family tag)
    public static final Item MERCHANT_GRIMOIRE = register("merchant_grimoire",
            props -> new GrimoireItem(props.stacksTo(1).rarity(Rarity.UNCOMMON), ModTags.Enchantments.MERCHANT));
    public static final Item AQUA_GRIMOIRE = register("aqua_grimoire",
            props -> new GrimoireItem(props.stacksTo(1).rarity(Rarity.RARE), ModTags.Enchantments.AQUA));
    public static final Item NETHER_GRIMOIRE = register("nether_grimoire",
            props -> new GrimoireItem(props.stacksTo(1).rarity(Rarity.RARE), ModTags.Enchantments.NETHER));
    public static final Item MALEVOLENT_GRIMOIRE = register("malevolent_grimoire",
            props -> new GrimoireItem(props.stacksTo(1).rarity(Rarity.RARE), ModTags.Enchantments.MALEVOLENT));
    public static final Item VAULTED_GRIMOIRE = register("vaulted_grimoire",
            props -> new GrimoireItem(props.stacksTo(1).rarity(Rarity.EPIC), ModTags.Enchantments.VAULTED));
    public static final Item PRIMORDIAL_GRIMOIRE = register("primordial_grimoire",
            props -> new GrimoireItem(props.stacksTo(1).rarity(Rarity.EPIC), ModTags.Enchantments.PRIMORDIAL));

    // Grimoire Cores
    public static final Item AQUA_CORE = register("aqua_core", props -> new Item(props.rarity(Rarity.RARE)));
    public static final Item NETHER_CORE = register("nether_core", props -> new Item(props.rarity(Rarity.RARE)));
    public static final Item CORRUPTION_CORE = register("corruption_core", props -> new Item(props.rarity(Rarity.RARE)));
    public static final Item TRIAL_CORE = register("trial_core", props -> new Item(props.rarity(Rarity.EPIC)));
    public static final Item END_CORE = register("end_core", props -> new Item(props.rarity(Rarity.EPIC)));
    public static final Item SCULK_CORE = register("sculk_core", props -> new Item(props.rarity(Rarity.EPIC)));

    private static <T extends Item> T register(String name, Function<Item.Properties, T> factory) {
        Identifier id = Identifier.fromNamespaceAndPath(Constants.MOD_ID, name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id);
        T item = factory.apply(new Item.Properties().setId(key));
        ITEMS.put(id, item);
        return item;
    }

    public static void registerAll(BiConsumer<Identifier, Item> registrar) {
        ITEMS.forEach(registrar);
    }

    public static void addToCreativeTab(java.util.function.Consumer<Item> output) {
        ITEMS.values().forEach(output);
    }


    public static class GrimoireItem extends Item {
        private final TagKey<Enchantment> familyTag;

        public GrimoireItem(Properties properties, TagKey<Enchantment> familyTag) {
            super(properties);
            this.familyTag = familyTag;
        }

        public TagKey<Enchantment> getFamilyTag() {
            return this.familyTag;
        }
    }
}

