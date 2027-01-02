package com.phantasmalknight.arcane_fundamentals.mixin;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VillagerTrade.class)
public abstract class VillagerTradeMixin {

    @Inject(method = "getOffer", at = @At("RETURN"), cancellable = true)
    private void arcaneFundamentals$capLibrarianBookLevel(
            LootContext lootContext,
            CallbackInfoReturnable<MerchantOffer> cir
    ) {
        MerchantOffer offer = cir.getReturnValue();
        if (offer == null) return;

        Entity trader = lootContext.getOptional(LootContextParams.THIS_ENTITY);
        if (!(trader instanceof Villager villager)
                || !villager.getVillagerData().profession().is(VillagerProfession.LIBRARIAN)) {
            return;
        }

        ItemStack result = offer.getResult();
        if (!result.is(Items.ENCHANTED_BOOK)) return;

        ItemEnchantments stored = result.get(DataComponents.STORED_ENCHANTMENTS);
        if (stored == null || stored.isEmpty()) return;

        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        int maxClampedLevel = 1;
        boolean wasClamped = false;

        for (Object2IntMap.Entry<Holder<Enchantment>> entry : stored.entrySet()) {
            int original = entry.getIntValue();
            int clamped = Math.min(original, 2);
            if (clamped < original) {
                wasClamped = true;
            }
            maxClampedLevel = Math.max(maxClampedLevel, clamped);
            mutable.set(entry.getKey(), clamped);
        }
        result.set(DataComponents.STORED_ENCHANTMENTS, mutable.toImmutable());

        if (wasClamped) {
            int realisticCost = Math.min(8 + villager.getRandom().nextInt(5 + maxClampedLevel * 3) + 3 * maxClampedLevel, 64);
            cir.setReturnValue(new MerchantOffer(
                    new ItemCost(Items.EMERALD, realisticCost),
                    offer.getItemCostB(),
                    result,
                    offer.getUses(),
                    offer.getMaxUses(),
                    offer.getXp(),
                    offer.getPriceMultiplier(),
                    offer.getDemand()
            ));
        }

    }
}
