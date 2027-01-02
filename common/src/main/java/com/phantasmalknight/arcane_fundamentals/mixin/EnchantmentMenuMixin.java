package com.phantasmalknight.arcane_fundamentals.mixin;

import com.phantasmalknight.arcane_fundamentals.mechanics.ArcaneEnchantmentMenu;
import com.phantasmalknight.arcane_fundamentals.mechanics.EnchantmentTreeHelper;
import com.phantasmalknight.arcane_fundamentals.mechanics.GrimoireStorage;
import com.phantasmalknight.arcane_fundamentals.mechanics.XpCostHelper;
import com.phantasmalknight.arcane_fundamentals.registry.ModItems;
import com.phantasmalknight.arcane_fundamentals.registry.ModTags;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mixin(EnchantmentMenu.class)
public abstract class EnchantmentMenuMixin extends AbstractContainerMenu implements ArcaneEnchantmentMenu {

    @Shadow @Final private Container enchantSlots;
    @Shadow @Final private ContainerLevelAccess access;
    @Shadow @Final private DataSlot enchantmentSeed;
    @Shadow @Final public int[] costs;

    @Unique
    private boolean arcaneFundamentals$loadingGrimoires = false;

    @Unique
    private final SimpleContainer arcaneFundamentals$grimoireRack = new SimpleContainer(6) {
        @Override
        public void setChanged() {
            super.setChanged();
            if (!EnchantmentMenuMixin.this.arcaneFundamentals$loadingGrimoires) {
                EnchantmentMenuMixin.this.access.execute((level, pos) -> {
                    if (level.getBlockEntity(pos) instanceof GrimoireStorage storage) {
                        for (int i = 0; i < 6; i++) {
                            storage.arcaneFundamentals$getGrimoires().set(i, this.getItem(i));
                        }
                        storage.arcaneFundamentals$markDirty();
                    }
                });
            }
            EnchantmentMenuMixin.this.slotsChanged(this);
        }
    };

    @Unique
    private final DataSlot arcaneFundamentals$bookshelfCount = DataSlot.standalone();

    @Unique
    private void arcaneFundamentals$updateBookshelves() {
        this.access.execute((level, pos) -> {
            int count = 0;
            for (net.minecraft.core.BlockPos offset : net.minecraft.world.level.block.EnchantingTableBlock.BOOKSHELF_OFFSETS) {
                if (net.minecraft.world.level.block.EnchantingTableBlock.isValidBookShelf(level, pos, offset)) {
                    count++;
                }
            }
            this.arcaneFundamentals$bookshelfCount.set(Math.min(15, count));
        });
    }


    @Unique
    private final List<Holder<Enchantment>> arcaneFundamentals$eligibleEnchantments = new ArrayList<>();

    protected EnchantmentMenuMixin(MenuType<?> menuType, int containerId) {
        super(menuType, containerId);
    }

    @Inject(
            method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/inventory/ContainerLevelAccess;)V",
            at = @At("TAIL")
    )
    private void arcaneFundamentals$setupCatalystAndGrimoireSlots(int containerId, Inventory inventory, ContainerLevelAccess access, CallbackInfo ci) {
        Slot oldCatalystSlot = this.slots.get(1);
        Slot catalystSlot = new Slot(this.enchantSlots, 1, oldCatalystSlot.x, oldCatalystSlot.y, Slot.Section.INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return EnchantmentTreeHelper.getCatalystTier(stack) > 0;
            }
        };
        catalystSlot.index = 1;
        this.slots.set(1, catalystSlot);

        Item[] orderedGrimoires = {
                ModItems.MERCHANT_GRIMOIRE,
                ModItems.AQUA_GRIMOIRE,
                ModItems.NETHER_GRIMOIRE,
                ModItems.MALEVOLENT_GRIMOIRE,
                ModItems.VAULTED_GRIMOIRE,
                ModItems.PRIMORDIAL_GRIMOIRE
        };
        for (int i = 0; i < orderedGrimoires.length; i++) {
            final Item requiredGrimoire = orderedGrimoires[i];
            this.addDataSlot(this.arcaneFundamentals$bookshelfCount);
            arcaneFundamentals$updateBookshelves();
            this.addSlot(new Slot(this.arcaneFundamentals$grimoireRack, i, -22, 6 + i * 18, Slot.Section.INPUT) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.is(requiredGrimoire);
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            });
        }

        access.execute((level, pos) -> {
            if (level.getBlockEntity(pos) instanceof GrimoireStorage storage) {
                this.arcaneFundamentals$loadingGrimoires = true;
                for (int i = 0; i < 6; i++) {
                    this.arcaneFundamentals$grimoireRack.setItem(i, storage.arcaneFundamentals$getGrimoires().get(i));
                }
                this.arcaneFundamentals$loadingGrimoires = false;
            }
        });
    }

    @Inject(method = "slotsChanged", at = @At("TAIL"))
    private void arcaneFundamentals$onSlotsChanged(Container container, CallbackInfo ci) {
        this.costs[0] = 0;
        this.costs[1] = 0;
        this.costs[2] = 0;
        this.access.execute((level, pos) -> {
            Player nearest = level.getNearestPlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 8.0, false);
            if (nearest != null) {
                arcaneFundamentals$refreshEligibleEnchantments(nearest);
            }
            arcaneFundamentals$updateBookshelves();
        });
    }

    @Unique
    private void arcaneFundamentals$refreshEligibleEnchantments(Player player) {
        this.arcaneFundamentals$eligibleEnchantments.clear();
        ItemStack gear = this.enchantSlots.getItem(0);
        if (gear.isEmpty()) {
            return;
        }
        player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).listElements().forEach(holder -> {
            if (!holder.is(EnchantmentTags.CURSE)
                    && holder.value().canEnchant(gear)
                    && EnchantmentTreeHelper.isFamilyUnlocked(holder, this.arcaneFundamentals$grimoireRack)) {
                this.arcaneFundamentals$eligibleEnchantments.add(holder);
            }
        });
        this.arcaneFundamentals$eligibleEnchantments.sort(
                Comparator.comparing((Holder<Enchantment> h) -> !EnchantmentTreeHelper.isInnate(h))
                        .thenComparing(h -> h.unwrapKey().map(k -> k.identifier().toString()).orElse(""))
        );
    }

    @Inject(method = "clickMenuButton", at = @At("HEAD"), cancellable = true)
    private void arcaneFundamentals$handleDeterministicNodeClick(Player player, int buttonId, CallbackInfoReturnable<Boolean> cir) {
        if (buttonId < 100) {
            return;
        }
        arcaneFundamentals$refreshEligibleEnchantments(player);

        int rowIndex = (buttonId / 10) - 10;
        int targetLevel = buttonId % 10;
        if (rowIndex < 0 || rowIndex >= this.arcaneFundamentals$eligibleEnchantments.size() || targetLevel < 1) {
            cir.setReturnValue(false);
            return;
        }

        ItemStack gear = this.enchantSlots.getItem(0);
        ItemStack catalyst = this.enchantSlots.getItem(1);
        if (gear.isEmpty()) {
            cir.setReturnValue(false);
            return;
        }

        Holder<Enchantment> chosen = this.arcaneFundamentals$eligibleEnchantments.get(rowIndex);
        int currentLevel = net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(chosen, gear);
        if (targetLevel != currentLevel + 1 || targetLevel > chosen.value().getMaxLevel()) {
            cir.setReturnValue(false);
            return;
        }
        if (!EnchantmentTreeHelper.isCompatibleWithExisting(chosen, gear)) {
            cir.setReturnValue(false);
            return;
        }
        if (!EnchantmentTreeHelper.isFamilyUnlocked(chosen, this.arcaneFundamentals$grimoireRack)) {
            cir.setReturnValue(false);
            return;
        }

        int requiredTier = EnchantmentTreeHelper.getRequiredCatalystTier(chosen, targetLevel);
        int providedTier = EnchantmentTreeHelper.getCatalystTier(catalyst);
        if (!player.hasInfiniteMaterials() && providedTier < requiredTier) {
            cir.setReturnValue(false);
            return;
        }

        int baseXp = EnchantmentTreeHelper.getBaseStepFlatXp(chosen, targetLevel);
        int catalystXp = EnchantmentTreeHelper.getCatalystPassiveXp(catalyst);
        int totalFlatXp = XpCostHelper.calculateTableEnchantCost(gear, baseXp, catalystXp, this.arcaneFundamentals$bookshelfCount.get());

        if (!player.hasInfiniteMaterials() && XpCostHelper.getTotalPlayerXp(player) < totalFlatXp) {
            cir.setReturnValue(false);
            return;
        }

        this.access.execute((level, pos) -> {
            XpCostHelper.deductFlatXp(player, totalFlatXp);
            gear.enchant(chosen, targetLevel);
            this.enchantSlots.setItem(0, gear);

            if (!player.hasInfiniteMaterials() && !catalyst.isEmpty()) {
                catalyst.shrink(1);
                if (catalyst.isEmpty()) {
                    this.enchantSlots.setItem(1, ItemStack.EMPTY);
                }
            }

            player.awardStat(Stats.ENCHANT_ITEM);
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.ENCHANTED_ITEM.trigger(serverPlayer, gear, targetLevel);
            }

            this.enchantSlots.setChanged();
            this.enchantmentSeed.set(player.getEnchantmentSeed());
            this.slotsChanged(this.enchantSlots);
            level.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.1F + 0.9F);
        });

        cir.setReturnValue(true);
    }

    @Inject(method = "quickMoveStack", at = @At("HEAD"), cancellable = true)
    private void arcaneFundamentals$handleShiftClicks(Player player, int slotIndex, CallbackInfoReturnable<ItemStack> cir) {
        Slot slot = this.slots.get(slotIndex);
        if (!slot.hasItem()) {
            return;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (slotIndex >= 38 && slotIndex < 44) {
            if (!this.moveItemStackTo(stack, 2, 38, true)) {
                cir.setReturnValue(ItemStack.EMPTY);
                return;
            }
            if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
            else slot.setChanged();
            cir.setReturnValue(copy);
            return;
        }

        if (slotIndex >= 2 && slotIndex < 38) {
            if (stack.is(ModTags.Items.GRIMOIRES)) {
                if (!this.moveItemStackTo(stack, 38, 44, false)) {
                    cir.setReturnValue(ItemStack.EMPTY);
                    return;
                }
                if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
                else slot.setChanged();
                cir.setReturnValue(copy);
                return;
            }
            if (EnchantmentTreeHelper.getCatalystTier(stack) > 0) {
                if (!this.moveItemStackTo(stack, 1, 2, false)) {
                    cir.setReturnValue(ItemStack.EMPTY);
                    return;
                }
                if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
                else slot.setChanged();
                cir.setReturnValue(copy);
            }
        }
    }
    @Override
    public Container arcaneFundamentals$getGrimoireRack() {
        return this.arcaneFundamentals$grimoireRack;
    }
    @Override
    public List<Holder<Enchantment>> arcaneFundamentals$getEligibleEnchantments() {
        this.slots.stream()
                .filter(s -> s.container instanceof Inventory)
                .findFirst()
                .ifPresent(s -> arcaneFundamentals$refreshEligibleEnchantments(((Inventory) s.container).player));
        return this.arcaneFundamentals$eligibleEnchantments;
    }
    @Override
    public int arcaneFundamentals$getBookshelfCount() {
        return this.arcaneFundamentals$bookshelfCount.get();
    }
}
