package com.phantasmalknight.arcane_fundamentals.mixin;

import com.phantasmalknight.arcane_fundamentals.registry.ModItems;
import com.phantasmalknight.arcane_fundamentals.registry.ModTags;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.function.Consumer;

@Mixin(LootTable.class)
public abstract class LootTableMixin {

    @Shadow @Final private Optional<Identifier> randomSequence;

    @Unique
    private static final Identifier WARDEN_LOOT = Identifier.withDefaultNamespace("entities/warden");
    @Unique
    private static final Identifier OMINOUS_SPAWNER_KEY_LOOT = Identifier.withDefaultNamespace("spawners/ominous/trial_chamber/key");

    @ModifyVariable(
            method = "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Consumer<ItemStack> arcaneFundamentals$autoEnchantGoldenLoot(Consumer<ItemStack> original, LootContext context) {
        return stack -> {
            if (!stack.isEmpty()
                    && stack.is(ModTags.Items.AUTO_ENCHANTED_GOLDEN_LOOT)
                    && !stack.isEnchanted()) {
                RandomSource random = context.getRandom();
                int enchantLevel = 20 + random.nextInt(11); // Level 20-30 late-stage trial preview
                stack = EnchantmentHelper.enchantItem(
                        random,
                        stack,
                        enchantLevel,
                        context.getLevel().registryAccess(),
                        context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(EnchantmentTags.ON_RANDOM_LOOT)
                );
            }
            original.accept(stack);
        };
    }

    @Inject(
            method = "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V",
            at = @At("TAIL")
    )
    private void arcaneFundamentals$injectCoreAndWardenDrops(LootContext context, Consumer<ItemStack> output, CallbackInfo ci) {
        if (this.randomSequence.isEmpty()) {
            return;
        }
        Identifier tableId = this.randomSequence.get();

        if (tableId.equals(WARDEN_LOOT)) {
            output.accept(new ItemStack(Items.OMINOUS_TRIAL_KEY));
        } else if (tableId.equals(OMINOUS_SPAWNER_KEY_LOOT)) {
            output.accept(new ItemStack(ModItems.TRIAL_CORE));
        }
    }
}
