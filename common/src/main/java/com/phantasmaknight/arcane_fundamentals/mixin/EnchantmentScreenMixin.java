package com.phantasmaknight.arcane_fundamentals.mixin;

import com.phantasmaknight.arcane_fundamentals.mechanics.ArcaneEnchantmentMenu;
import com.phantasmaknight.arcane_fundamentals.mechanics.EnchantmentTreeHelper;
import com.phantasmaknight.arcane_fundamentals.mechanics.XpCostHelper;
import com.phantasmaknight.arcane_fundamentals.registry.ModTags;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin extends AbstractContainerScreen<EnchantmentMenu> {

    @Unique
    private static final int TREE_OFFSET_X = 176;
    @Unique
    private static final int TREE_OFFSET_Y = 14;
    @Unique
    private static final int TREE_WIDTH = 196;
    @Unique
    private static final int TREE_HEIGHT = 142;
    @Unique
    private static final int ROW_HEIGHT = 20;
    @Unique
    private static final int VISIBLE_ROWS = 7;

    @Unique
    private int arcaneFundamentals$scrollOffset = 0;
    @Unique
    private ItemStack arcaneFundamentals$lastGear = ItemStack.EMPTY;

    public EnchantmentScreenMixin(EnchantmentMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void arcaneFundamentals$setupSpaciousLayout(CallbackInfo ci) {
        this.clearWidgets();
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY) {
        if (mouseX >= this.leftPos + TREE_OFFSET_X && mouseX <= this.leftPos + TREE_OFFSET_X + TREE_WIDTH + 6
                && mouseY >= this.topPos && mouseY <= this.topPos + this.imageHeight) {
            return false;
        }
        if (mouseX >= this.leftPos - 28 && mouseX <= this.leftPos && mouseY >= this.topPos - 6 && mouseY <= this.topPos + 120) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY);
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void arcaneFundamentals$drawGrimoireRackAndTree(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        int left = this.leftPos;
        int top = this.topPos;

        //Left-side 6-slot Grimoire Rack frame
        graphics.fill(left - 27, top - 6, left - 1, top + 118, 0xEE1B1724);
        graphics.outline(left - 27, top - 6, 26, 124, 0xFF7B649E);
        for (int i = 0; i < 6; i++) {
            int sy = top + 5 + i * 18;
            graphics.fill(left - 23, sy, left - 5, sy + 18, 0xFF2B2536);
            graphics.outline(left - 23, sy, 18, 18, 0xFF9A80C4);
        }

        // Clean Status & Legend box in vanilla's old 3-button slot area
        int infoX = left + 60;
        int infoY = top + 14;
        graphics.fill(infoX, infoY, infoX + 108, infoY + 57, 0xFF17131E);
        graphics.outline(infoX, infoY, 108, 57, 0xFF4E4361);
        int curXp = this.minecraft != null && this.minecraft.player != null
                ? XpCostHelper.getTotalPlayerXp(this.minecraft.player) : 0;
        graphics.text(this.font, "Your XP: " + curXp, infoX + 5, infoY + 6, 0xFF69F0AE, false);
        graphics.text(this.font, "Gold: Unlocked", infoX + 5, infoY + 19, 0xFFFFD54F, false);
        graphics.text(this.font, "Blue: Ready", infoX + 5, infoY + 31, 0xFF4FC3F7, false);
        graphics.text(this.font, "Red: Locked", infoX + 5, infoY + 43, 0xFFE57373, false);


        //Right-Hand Advancement Tree Panel
        int panelX = left + TREE_OFFSET_X - 3;
        int panelY = top;
        graphics.fill(panelX, panelY, panelX + TREE_WIDTH + 8, panelY + this.imageHeight, 0xFFC6C6C6);
        graphics.outline(panelX, panelY, TREE_WIDTH + 8, this.imageHeight, 0xFF373737);
        graphics.text(this.font, "Arcane Paths", panelX + 6, panelY + 4, 0xFF404040, false);

        int treeX = left + TREE_OFFSET_X;
        int treeY = top + TREE_OFFSET_Y;
        graphics.fill(treeX, treeY, treeX + TREE_WIDTH, treeY + TREE_HEIGHT, 0xFF17131E);
        graphics.outline(treeX, treeY, TREE_WIDTH, TREE_HEIGHT, 0xFF4E4361);

        ItemStack gear = this.menu.getSlot(0).getItem();
        if (!ItemStack.isSameItemSameComponents(gear, this.arcaneFundamentals$lastGear)) {
            this.arcaneFundamentals$lastGear = gear.copy();
            this.arcaneFundamentals$scrollOffset = 0;
        }

        if (gear.isEmpty() || !(this.menu instanceof ArcaneEnchantmentMenu arcaneMenu)) {
            graphics.centeredText(this.font, Component.literal("Place Gear to View Enchantment Paths"), treeX + TREE_WIDTH / 2, treeY + TREE_HEIGHT / 2 - 4, 0xFF9A94A8);
            return;
        }

        List<Holder<Enchantment>> list = arcaneMenu.arcaneFundamentals$getEligibleEnchantments();
        if (list.isEmpty()) {
            graphics.centeredText(this.font, Component.literal("No Eligible Enchantments"), treeX + TREE_WIDTH / 2, treeY + TREE_HEIGHT / 2 - 4, 0xFF9A94A8);
            return;
        }

        int maxScroll = Math.max(0, list.size() - VISIBLE_ROWS);
        this.arcaneFundamentals$scrollOffset = Math.clamp(this.arcaneFundamentals$scrollOffset, 0, maxScroll);

        ItemStack catalyst = this.menu.getSlot(1).getItem();
        int providedTier = EnchantmentTreeHelper.getCatalystTier(catalyst);
        int catalystXp = EnchantmentTreeHelper.getCatalystPassiveXp(catalyst);
        int playerXp = this.minecraft != null && this.minecraft.player != null
                ? XpCostHelper.getTotalPlayerXp(this.minecraft.player) : 0;
        boolean creative = this.minecraft != null && this.minecraft.player != null
                && this.minecraft.player.hasInfiniteMaterials();

        List<Component> hoveredTooltip = null;
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        int contentWidth = TREE_WIDTH - 12;

        for (int vis = 0; vis < VISIBLE_ROWS; vis++) {
            int idx = this.arcaneFundamentals$scrollOffset + vis;
            if (idx >= list.size()) break;

            Holder<Enchantment> ench = list.get(idx);
            int rowY = treeY + 1 + vis * ROW_HEIGHT;
            graphics.fill(treeX + 2, rowY + 1, treeX + contentWidth, rowY + ROW_HEIGHT - 1, 0xFF231D2E);

            String name = ench.value().description().getString();
            if (name.length() > 17) name = name.substring(0, 16) + ".";
            graphics.text(this.font, name, treeX + 5, rowY + 6, 0xFFE8E4F0, false);

            int maxLvl = ench.value().getMaxLevel();
            int curLvl = EnchantmentHelper.getItemEnchantmentLevel(ench, gear);
            boolean compatible = EnchantmentTreeHelper.isCompatibleWithExisting(ench, gear);
            boolean familyUnlocked = EnchantmentTreeHelper.isFamilyUnlocked(ench, arcaneMenu.arcaneFundamentals$getGrimoireRack());

            int nodeStartX = treeX + 102;
            int stepX = 16;

            if (maxLvl > 1) {
                graphics.fill(nodeStartX + 6, rowY + 9, nodeStartX + (maxLvl - 1) * stepX + 6, rowY + 11, 0xFF6E6380);
            }

            for (int lvl = 1; lvl <= maxLvl; lvl++) {
                int nx = nodeStartX + (lvl - 1) * stepX;
                int ny = rowY + 4;
                int size = 12;

                boolean unlocked = lvl <= curLvl;
                boolean isNext = lvl == curLvl + 1 && compatible;
                int reqTier = EnchantmentTreeHelper.getRequiredCatalystTier(ench, lvl);
                int baseXp = EnchantmentTreeHelper.getBaseStepFlatXp(ench, lvl);
                int totalXp = XpCostHelper.calculateTableEnchantCost(gear, baseXp, catalystXp);
                boolean canAfford = creative || (familyUnlocked && providedTier >= reqTier && playerXp >= totalXp);

                int fillCol = unlocked ? 0xFF2E7D32 : (isNext ? (canAfford ? 0xFF1565C0 : 0xFF4F1D1D) : 0xFF1B1822);
                int borderCol = unlocked ? 0xFFFFD54F : (isNext ? (canAfford ? 0xFF4FC3F7 : 0xFFE57373) : 0xFF4E4759);

                graphics.fill(nx, ny, nx + size, ny + size, fillCol);
                graphics.outline(nx, ny, size, size, borderCol);
                graphics.text(this.font, String.valueOf(lvl), nx + 3, ny + 2, 0xFFFFFFFF, false);

                if (mouseX >= nx && mouseX < nx + size && mouseY >= ny && mouseY < ny + size) {
                    hoveredTooltip = arcaneFundamentals$buildNodeTooltip(
                            ench, lvl, unlocked, compatible, familyUnlocked, reqTier, providedTier, baseXp, catalystXp, totalXp, gear
                    );
                }
            }
        }

        int scrollX = treeX + contentWidth + 1;
        graphics.fill(scrollX, treeY + 1, treeX + TREE_WIDTH - 1, treeY + TREE_HEIGHT / 2 - 1,
                this.arcaneFundamentals$scrollOffset > 0 ? 0xFF3E354F : 0xFF1F1B26);
        graphics.text(this.font, "^", scrollX + 2, treeY + 30, 0xFFFFFFFF, false);

        graphics.fill(scrollX, treeY + TREE_HEIGHT / 2 + 1, treeX + TREE_WIDTH - 1, treeY + TREE_HEIGHT - 1,
                this.arcaneFundamentals$scrollOffset < maxScroll ? 0xFF3E354F : 0xFF1F1B26);
        graphics.text(this.font, "v", scrollX + 2, treeY + TREE_HEIGHT / 2 + 30, 0xFFFFFFFF, false);

        if (hoveredTooltip != null) {
            graphics.setComponentTooltipForNextFrame(this.font, hoveredTooltip, mouseX, mouseY);
        }
    }


    @Unique
    private static List<Component> arcaneFundamentals$buildNodeTooltip(
            Holder<Enchantment> ench, int lvl, boolean unlocked, boolean compatible,
            boolean familyUnlocked, int reqTier, int providedTier, int baseXp, int catalystXp, int totalXp, ItemStack gear
    ) {
        List<Component> lines = new ArrayList<>();
        lines.add(Enchantment.getFullname(ench, lvl));
        if (unlocked) {
            lines.add(Component.literal("Unlocked").withStyle(ChatFormatting.GREEN));
            return lines;
        }
        if (!compatible) {
            lines.add(Component.literal("Incompatible with existing enchantment").withStyle(ChatFormatting.RED));
            return lines;
        }
        String famName = arcaneFundamentals$getFamilyLabel(ench);
        lines.add(Component.literal("Family: " + famName)
                .withStyle(familyUnlocked ? ChatFormatting.AQUA : ChatFormatting.RED));
        lines.add(Component.literal("Requires Tier " + reqTier + "+ Catalyst")
                .withStyle(providedTier >= reqTier ? ChatFormatting.GRAY : ChatFormatting.RED));
        lines.add(Component.literal("Cost: " + totalXp + " XP")
                .withStyle(ChatFormatting.GOLD));
        return lines;

    }

    @Unique
    private static String arcaneFundamentals$getFamilyLabel(Holder<Enchantment> ench) {
        if (ench.is(ModTags.Enchantments.MERCHANT)) return "Merchant Grimoire";
        if (ench.is(ModTags.Enchantments.AQUA)) return "Aqua Grimoire";
        if (ench.is(ModTags.Enchantments.NETHER)) return "Nether Grimoire";
        if (ench.is(ModTags.Enchantments.MALEVOLENT)) return "Malevolent Grimoire";
        if (ench.is(ModTags.Enchantments.VAULTED)) return "Vaulted Grimoire";
        if (ench.is(ModTags.Enchantments.PRIMORDIAL)) return "Primordial Grimoire";
        return "Innate";
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.isLeftMouse() && this.menu instanceof ArcaneEnchantmentMenu arcaneMenu) {
            int treeX = this.leftPos + TREE_OFFSET_X;
            int treeY = this.topPos + TREE_OFFSET_Y;
            double mx = event.x();
            double my = event.y();

            if (mx >= treeX && mx < treeX + TREE_WIDTH && my >= treeY && my < treeY + TREE_HEIGHT) {
                List<Holder<Enchantment>> list = arcaneMenu.arcaneFundamentals$getEligibleEnchantments();
                int maxScroll = Math.max(0, list.size() - VISIBLE_ROWS);
                int scrollX = treeX + TREE_WIDTH - 11;

                if (mx >= scrollX && maxScroll > 0) {
                    if (my < treeY + TREE_HEIGHT / 2.0 && this.arcaneFundamentals$scrollOffset > 0) {
                        this.arcaneFundamentals$scrollOffset--;
                        return true;
                    }
                    if (my >= treeY + TREE_HEIGHT / 2.0 && this.arcaneFundamentals$scrollOffset < maxScroll) {
                        this.arcaneFundamentals$scrollOffset++;
                        return true;
                    }
                }

                ItemStack gear = this.menu.getSlot(0).getItem();
                if (!gear.isEmpty() && this.minecraft != null && this.minecraft.gameMode != null && this.minecraft.player != null) {
                    for (int vis = 0; vis < VISIBLE_ROWS; vis++) {
                        int idx = this.arcaneFundamentals$scrollOffset + vis;
                        if (idx >= list.size()) break;

                        Holder<Enchantment> ench = list.get(idx);
                        int maxLvl = ench.value().getMaxLevel();
                        int nodeStartX = treeX + 102;
                        int stepX = 16;
                        int ny = treeY + 1 + vis * ROW_HEIGHT + 4;

                        for (int lvl = 1; lvl <= maxLvl; lvl++) {
                            int nx = nodeStartX + (lvl - 1) * stepX;
                            if (mx >= nx && mx < nx + 12 && my >= ny && my < ny + 12) {
                                int buttonId = (idx + 10) * 10 + lvl;
                                if (this.menu.clickMenuButton(this.minecraft.player, buttonId)) {
                                    this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
                                }
                                return true;
                            }
                        }
                    }
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        int treeX = this.leftPos + TREE_OFFSET_X;
        int treeY = this.topPos + TREE_OFFSET_Y;
        if (mouseX >= treeX && mouseX < treeX + TREE_WIDTH && mouseY >= treeY && mouseY < treeY + TREE_HEIGHT
                && this.menu instanceof ArcaneEnchantmentMenu arcaneMenu) {
            int maxScroll = Math.max(0, arcaneMenu.arcaneFundamentals$getEligibleEnchantments().size() - VISIBLE_ROWS);
            if (maxScroll > 0) {
                this.arcaneFundamentals$scrollOffset = Math.clamp(
                        this.arcaneFundamentals$scrollOffset - (int) Math.signum(scrollY), 0, maxScroll
                );
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}