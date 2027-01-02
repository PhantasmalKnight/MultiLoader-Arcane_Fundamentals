package com.phantasmalknight.arcane_fundamentals.mixin;

import net.minecraft.client.gui.screens.inventory.AnvilScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(AnvilScreen.class)
public abstract class AnvilScreenMixin {

    @ModifyConstant(method = "extractLabels", constant = @Constant(intValue = 40), require = 0)
    private int arcaneFundamentals$removeScreenTooExpensiveCap(int original) {
        return Integer.MAX_VALUE;
    }

    @ModifyArg(
            method = "extractLabels",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)V"
            ),
            index = 1,
            require = 0
    )
    private Component arcaneFundamentals$formatFlatXpLabel(Component original) {
        String text = original.getString();
        // Extract the numeric cost from vanilla's "Enchantment Cost: <number>" label
        String digits = text.replaceAll("[^0-9]", "");
        if (!digits.isEmpty()) {
            return Component.translatable("container.arcane_fundamentals.anvil.xp_cost", digits);
        }
        return original;
    }
}
