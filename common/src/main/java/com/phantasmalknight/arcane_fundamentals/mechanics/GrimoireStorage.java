package com.phantasmalknight.arcane_fundamentals.mechanics;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;

public interface GrimoireStorage {
    NonNullList<ItemStack> arcaneFundamentals$getGrimoires();
    void arcaneFundamentals$markDirty();
}
