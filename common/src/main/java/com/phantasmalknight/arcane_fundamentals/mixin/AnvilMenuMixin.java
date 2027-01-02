package com.phantasmalknight.arcane_fundamentals.mixin;

import com.phantasmalknight.arcane_fundamentals.mechanics.XpCostHelper;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin {

    @Shadow @Final private DataSlot cost;

    @ModifyConstant(method = "createResult", constant = @Constant(intValue = 40), require = 0)
    private int arcaneFundamentals$removeTooExpensiveCap(int original) {
        return Integer.MAX_VALUE;
    }

    @Inject(method = "createResult", at = @At("TAIL"))
    private void arcaneFundamentals$applyFlatXpAndFreeMaterialRepair(CallbackInfo ci) {
        AnvilMenu self = (AnvilMenu) (Object) this;
        ItemStack result = self.getSlot(2).getItem();
        if (result.isEmpty()) {
            return;
        }

        ItemStack left = self.getSlot(0).getItem();
        ItemStack right = self.getSlot(1).getItem();

        // Strip cumulative prior-work penalty so repair/enchant costs never spiral
        result.set(DataComponents.REPAIR_COST, 0);

        if (arcaneFundamentals$isPureRepairOrRename(left, right, result)) {
            this.cost.set(0);
        } else {
            int rawCost = this.cost.get();
            if (rawCost > 0) {
                this.cost.set(XpCostHelper.calculateFlatBookApplyCost(left, rawCost));
            }
        }
    }

    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void arcaneFundamentals$allowPickupWithFlatXp(Player player, boolean hasItem, CallbackInfoReturnable<Boolean> cir) {
        if (!hasItem) {
            return;
        }
        int xpCost = this.cost.get();
        if (player.hasInfiniteMaterials() || xpCost <= 0 || XpCostHelper.getTotalPlayerXp(player) >= xpCost) {
            cir.setReturnValue(true);
        } else {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "onTake", at = @At("HEAD"))
    private void arcaneFundamentals$deductFlatXpInsteadOfLevels(Player player, ItemStack carried, CallbackInfo ci) {
        int xpCost = this.cost.get();
        if (!player.hasInfiniteMaterials() && xpCost > 0) {
            XpCostHelper.deductFlatXp(player, xpCost);
            // Zero out cost so vanilla onTake does not also subtract levels
            this.cost.set(0);
        }
    }

    @Unique
    private boolean arcaneFundamentals$isPureRepairOrRename(ItemStack left, ItemStack right, ItemStack result) {
        if (right.isEmpty()) {
            return true; // Pure rename
        }
        if (left.isValidRepairItem(right)) {
            return true; // Pure material repair (Ingots, Diamonds, Rose Gold, etc.)
        }
        // Combining two items where enchantments did not change (pure durability merge)
        return EnchantmentHelper.getEnchantmentsForCrafting(left)
                .equals(EnchantmentHelper.getEnchantmentsForCrafting(result));
    }
}
