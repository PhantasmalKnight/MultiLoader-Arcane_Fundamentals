package com.phantasmalknight.arcane_fundamentals.mechanics;

import net.minecraft.core.Holder;
import net.minecraft.world.Container;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;

public interface ArcaneEnchantmentMenu {
    Container arcaneFundamentals$getGrimoireRack();
    List<Holder<Enchantment>> arcaneFundamentals$getEligibleEnchantments();

    int arcaneFundamentals$getBookshelfCount();

}
