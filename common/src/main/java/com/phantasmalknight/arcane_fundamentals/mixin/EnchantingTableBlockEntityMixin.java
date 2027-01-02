package com.phantasmalknight.arcane_fundamentals.mixin;

import com.phantasmalknight.arcane_fundamentals.mechanics.GrimoireStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnchantingTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantingTableBlockEntity.class)
public abstract class EnchantingTableBlockEntityMixin extends BlockEntity implements GrimoireStorage {

    @Unique
    private final NonNullList<ItemStack> arcaneFundamentals$grimoires = NonNullList.withSize(6, ItemStack.EMPTY);

    public EnchantingTableBlockEntityMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void arcaneFundamentals$saveGrimoires(ValueOutput output, CallbackInfo ci) {
        ContainerHelper.saveAllItems(output, this.arcaneFundamentals$grimoires);
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void arcaneFundamentals$loadGrimoires(ValueInput input, CallbackInfo ci) {
        this.arcaneFundamentals$grimoires.clear();
        ContainerHelper.loadAllItems(input, this.arcaneFundamentals$grimoires);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level != null && !this.level.isClientSide()) {
            Containers.dropContents(this.level, pos, this.arcaneFundamentals$grimoires);
        }
    }

    @Override
    public NonNullList<ItemStack> arcaneFundamentals$getGrimoires() {
        return this.arcaneFundamentals$grimoires;
    }

    @Override
    public void arcaneFundamentals$markDirty() {
        this.setChanged();
    }
}
