package com.phantasmalknight.arcane_fundamentals.mixin;

import com.phantasmalknight.arcane_fundamentals.registry.ModItems;
import com.phantasmalknight.arcane_fundamentals.mechanics.EnchantmentTreeHelper;
import com.phantasmalknight.arcane_fundamentals.mechanics.XpCostHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Locale;

@Mixin(ItemStack.class)
public abstract class ItemStackTooltipMixin {

    @Inject(method = "getTooltipLines", at = @At("RETURN"))
    private void arcaneFundamentals$appendTooltips(
            Item.TooltipContext context,
            @Nullable Player player,
            TooltipFlag flag,
            CallbackInfoReturnable<List<Component>> cir
    ) {
        ItemStack self = (ItemStack) (Object) this;
        List<Component> tooltip = cir.getReturnValue();

        // 1. Catalyst Tooltip
        int tier = EnchantmentTreeHelper.getCatalystTier(self);
        if (tier > 0) {
            int passiveXp = EnchantmentTreeHelper.getCatalystPassiveXp(self);
            tooltip.add(Component.translatable("tooltip.arcane_fundamentals.catalyst_tier", tier)
                    .withStyle(ChatFormatting.AQUA));
            tooltip.add(Component.translatable("tooltip.arcane_fundamentals.catalyst_xp", passiveXp)
                    .withStyle(ChatFormatting.GRAY));
        }

        // 2. Material Affinity Tooltip (for any item with DataComponents.ENCHANTABLE)
        if (self.has(DataComponents.ENCHANTABLE)) {
            float multiplier = XpCostHelper.getMaterialCostMultiplier(self);
            ChatFormatting color = multiplier < 1.0f ? ChatFormatting.GREEN
                    : (multiplier > 1.0f ? ChatFormatting.RED : ChatFormatting.GRAY);

            String formatted = String.format(Locale.ROOT, "%.2fx", multiplier);
            tooltip.add(Component.translatable("tooltip.arcane_fundamentals.affinity", formatted)
                    .withStyle(color));
        }

        // 3. Grimoire Unlocked Enchantments Tooltip
        if (self.getItem() instanceof ModItems.GrimoireItem grimoire && context.registries() != null) {
            TagKey<Enchantment> familyTag = grimoire.getFamilyTag();
            HolderLookup.RegistryLookup<Enchantment> enchantRegistry =
                    context.registries().lookupOrThrow(Registries.ENCHANTMENT);

            tooltip.add(Component.translatable("tooltip.arcane_fundamentals.grimoire_header")
                    .withStyle(ChatFormatting.LIGHT_PURPLE));

            enchantRegistry.get(familyTag).ifPresent(holders -> {
                for (Holder<Enchantment> holder : holders) {
                    Component name = holder.value().description().copy().withStyle(ChatFormatting.GRAY);
                    tooltip.add(Component.literal(" • ").withStyle(ChatFormatting.DARK_PURPLE).append(name));
                }
            });
        }
    }
}
