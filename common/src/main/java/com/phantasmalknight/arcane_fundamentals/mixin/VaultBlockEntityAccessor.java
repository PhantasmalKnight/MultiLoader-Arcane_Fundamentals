package com.phantasmalknight.arcane_fundamentals.mixin;

import net.minecraft.world.level.block.entity.vault.VaultBlockEntity;
import net.minecraft.world.level.block.entity.vault.VaultConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(VaultBlockEntity.class)
public interface VaultBlockEntityAccessor {

    @Accessor("config")
    void arcaneFundamentals$setConfig(VaultConfig config);
}
