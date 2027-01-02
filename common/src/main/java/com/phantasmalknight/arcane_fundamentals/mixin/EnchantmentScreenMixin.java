package com.phantasmalknight.arcane_fundamentals.mixin;

import com.phantasmalknight.arcane_fundamentals.mechanics.ArcaneEnchantmentMenu;
import com.phantasmalknight.arcane_fundamentals.mechanics.EnchantmentTreeHelper;
import com.phantasmalknight.arcane_fundamentals.mechanics.XpCostHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.advancements.AdvancementWidgetType;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.EnchantmentScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(EnchantmentScreen.class)
public abstract class EnchantmentScreenMixin extends AbstractContainerScreen<EnchantmentMenu> {

    @Unique
    private static final Identifier ADVANCEMENT_WINDOW =
            Identifier.withDefaultNamespace("textures/gui/advancements/window.png");
    @Unique
    private static final Identifier STONE_TILE =
            Identifier.withDefaultNamespace("textures/block/stone.png");
    @Unique
    private static final Identifier SLOT_SPRITE =
            Identifier.withDefaultNamespace("container/slot");

    @Unique private static final int WIN_WIDTH = 316;
    @Unique private static final int WIN_HEIGHT = 124;
    @Unique private static final int WIN_OFFSET_X = -70; // Centers 316px over 176px (176/2 - 316/2 = -70)
    @Unique private static final int WIN_OFFSET_Y = -126;
    @Unique private static final int INSIDE_X = 9;
    @Unique private static final int INSIDE_Y = 18;
    @Unique private static final int INSIDE_W = 298;
    @Unique private static final int INSIDE_H = 97;
    @Unique private static final int ROW_HEIGHT = 30;
    @Unique private static final int VISIBLE_ROWS = 3;
    @Unique private static final Identifier SCROLLER_SPRITE =
            Identifier.withDefaultNamespace("container/villager/scroller");



    @Unique
    private int arcaneFundamentals$scrollOffset = 0;
    @Unique
    private ItemStack arcaneFundamentals$lastGear = ItemStack.EMPTY;

    public EnchantmentScreenMixin(EnchantmentMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void arcaneFundamentals$setupTopBottomLayout(CallbackInfo ci) {
        this.clearWidgets();
        if (this.height >= 286) {
        }
    }

    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY) {
        int winX = this.leftPos + WIN_OFFSET_X;
        int winY = this.topPos + WIN_OFFSET_Y;
        if (mouseX >= winX && mouseX <= winX + WIN_WIDTH && mouseY >= winY && mouseY <= winY + WIN_HEIGHT) {
            return false;
        }
        if (mouseX >= this.leftPos - 32 && mouseX <= this.leftPos + this.imageWidth
                && mouseY >= this.topPos - 8 && mouseY <= this.topPos + this.imageHeight + 8) {
            return false;
        }
        return super.hasClickedOutside(mouseX, mouseY);
    }


    @Inject(method = "extractBackground", at = @At("HEAD"))
    private void arcaneFundamentals$restoreVanillaBlitWidth(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        ((AbstractContainerScreenAccessor) this).arcaneFundamentals$setImageWidth(176);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void arcaneFundamentals$clearVanillaWidgets(CallbackInfo ci) {
        this.clearWidgets();
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void arcaneFundamentals$drawGrimoireRackAndTree(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        int left = this.leftPos;
        int top = this.topPos;
        int bookshelves = (this.menu instanceof ArcaneEnchantmentMenu am) ? am.arcaneFundamentals$getBookshelfCount() : 0;


        //Left-side 6-slot Grimoire Rack with vanilla beveled frame
        int rackX = left - 27;
        int rackY = top + 1;
        int rackW = 26;
        int rackH = 116;
        graphics.fill(rackX, rackY, rackX + rackW, rackY + rackH, 0xFFC6C6C6);
        graphics.horizontalLine(rackX, rackX + rackW - 1, rackY, 0xFFFFFFFF);
        graphics.verticalLine(rackX, rackY, rackY + rackH - 1, 0xFFFFFFFF);
        graphics.horizontalLine(rackX, rackX + rackW - 1, rackY + rackH - 1, 0xFF555555);
        graphics.verticalLine(rackX + rackW - 1, rackY, rackY + rackH - 1, 0xFF555555);
        for (int i = 0; i < 6; i++) {
            graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_SPRITE, left - 23, top + 5 + i * 18, 18, 18);
        }

        //Vanilla Status Card inside the old 3-RNG-button area (left+60..168, top+14..71)
        int infoX = left + 60;
        int infoY = top + 14;
        graphics.fill(infoX, infoY, infoX + 108, infoY + 57, 0xFF1B1624);
        graphics.outline(infoX, infoY, 108, 57, 0xFF4E4361);
        int curXp = this.minecraft != null && this.minecraft.player != null
                ? XpCostHelper.getTotalPlayerXp(this.minecraft.player) : 0;
        graphics.text(this.font, "Your XP: " + curXp, infoX + 5, infoY + 4, 0xFF69F0AE, false);
        graphics.text(this.font, "Shelves: -" + bookshelves + "%", infoX + 5, infoY + 15, 0xFF81D4FA, false);
        graphics.text(this.font, "Gold: Unlocked", infoX + 5, infoY + 26, 0xFFFFD54F, false);
        graphics.text(this.font, "Aqua: Ready", infoX + 5, infoY + 37, 0xFF55FFFF, false);
        graphics.text(this.font, "Red: Locked", infoX + 5, infoY + 47, 0xFFFF6B6B, false);


        //Symmetrical Top Advancement Window (316 x 112) centered above the Enchanting Table
        int winX = left + WIN_OFFSET_X;
        int winY = top + WIN_OFFSET_Y;
        int inX = winX + INSIDE_X;
        int inY = winY + INSIDE_Y;

        for (int tx = 0; tx < INSIDE_W; tx += 16) {
            for (int ty = 0; ty < INSIDE_H; ty += 16) {
                int w = Math.min(16, INSIDE_W - tx);
                int h = Math.min(16, INSIDE_H - ty);
                graphics.blit(GuiPipeline.TEXTURED, STONE_TILE, inX + tx, inY + ty, 0.0F, 0.0F, w, h, 16, 16);
            }
        }
        graphics.fill(inX, inY, inX + INSIDE_W, inY + INSIDE_H, 0x77000000);

        // Stitch left & right halves of Advancement window frame cleanly to 316 x 112
        graphics.blit(GuiPipeline.TEXTURED, ADVANCEMENT_WINDOW, winX, winY, 0.0F, 0.0F, 160, 60, 256, 256);
        graphics.blit(GuiPipeline.TEXTURED, ADVANCEMENT_WINDOW, winX + 160, winY, 96.0F, 0.0F, 156, 60, 256, 256);
        graphics.blit(GuiPipeline.TEXTURED, ADVANCEMENT_WINDOW, winX, winY + 60, 0.0F, 76.0F, 160, 64, 256, 256);
        graphics.blit(GuiPipeline.TEXTURED, ADVANCEMENT_WINDOW, winX + 160, winY + 60, 96.0F, 76.0F, 156, 64, 256, 256);
        graphics.text(this.font, "Arcane Paths", winX + 8, winY + 6, 0xFF404040, false);


        ItemStack gear = this.menu.getSlot(0).getItem();
        if (gear.isEmpty() != this.arcaneFundamentals$lastGear.isEmpty() || !ItemStack.isSameItem(gear, this.arcaneFundamentals$lastGear)) {
            this.arcaneFundamentals$lastGear = gear.copy();
            this.arcaneFundamentals$scrollOffset = 0;
        }

        if (gear.isEmpty() || !(this.menu instanceof ArcaneEnchantmentMenu arcaneMenu)) {
            graphics.centeredText(this.font, Component.literal("Place Gear to View Advancement Paths"), inX + INSIDE_W / 2, inY + INSIDE_H / 2 - 4, 0xFFFFFFFF);
            return;
        }

        List<Holder<Enchantment>> list = arcaneMenu.arcaneFundamentals$getEligibleEnchantments();
        if (list.isEmpty()) {
            graphics.centeredText(this.font, Component.literal("No Eligible Enchantments"), inX + INSIDE_W / 2, inY + INSIDE_H / 2 - 4, 0xFFFFFFFF);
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
        int contentWidth = INSIDE_W - 12;

        for (int vis = 0; vis < VISIBLE_ROWS; vis++) {
            int idx = this.arcaneFundamentals$scrollOffset + vis;
            if (idx >= list.size()) break;

            Holder<Enchantment> ench = list.get(idx);
            int rowY = inY + 5 + vis * ROW_HEIGHT;

            // Enchantment title on the left
            graphics.text(this.font, ench.value().description().getString(), inX + 6, rowY + 11, 0xFFFFFFFF, true);

            int maxLvl = ench.value().getMaxLevel();
            int curLvl = EnchantmentHelper.getItemEnchantmentLevel(ench, gear);
            boolean compatible = EnchantmentTreeHelper.isCompatibleWithExisting(ench, gear);
            boolean familyUnlocked = EnchantmentTreeHelper.isFamilyUnlocked(ench, arcaneMenu.arcaneFundamentals$getGrimoireRack());

            int nodeStartX = inX + 124;
            int stepX = 29;

            // Authentic Advancement two-pass black/white connector line
            if (maxLvl > 1) {
                int lineStart = nodeStartX + 13;
                int lineEnd = nodeStartX + (maxLvl - 1) * stepX + 13;
                int lineY = rowY + 15;
                graphics.horizontalLine(lineStart, lineEnd, lineY - 1, 0xFF000000);
                graphics.horizontalLine(lineStart, lineEnd, lineY + 1, 0xFF000000);
                graphics.horizontalLine(lineStart, lineEnd, lineY, 0xFFFFFFFF);
            }

            for (int lvl = 1; lvl <= maxLvl; lvl++) {
                int nx = nodeStartX + (lvl - 1) * stepX;
                int ny = rowY + 2;

                boolean unlocked = lvl <= curLvl;
                boolean isNext = lvl == curLvl + 1 && compatible;
                int reqTier = EnchantmentTreeHelper.getRequiredCatalystTier(ench, lvl);
                int baseXp = EnchantmentTreeHelper.getBaseStepFlatXp(ench, lvl);
                int totalXp = XpCostHelper.calculateTableEnchantCost(gear, baseXp, catalystXp, bookshelves);
                boolean canAfford = creative || (familyUnlocked && providedTier >= reqTier && playerXp >= totalXp);
                AdvancementType frameType = (lvl == maxLvl && maxLvl > 1) ? AdvancementType.GOAL : AdvancementType.TASK;
                AdvancementWidgetType widgetType = unlocked ? AdvancementWidgetType.OBTAINED : AdvancementWidgetType.UNOBTAINED;
                graphics.blitSprite(GuiPipeline.TEXTURED, widgetType.frameSprite(frameType), nx, ny, 26, 26);

                // Roman Numeral inside the Advancement frame
                Component numeral = Component.translatable("enchantment.level." + lvl);
                int textCol = unlocked ? 0xFFFFD54F : (isNext ? (canAfford ? 0xFF55FFFF : 0xFFFF6B6B) : 0xFFAAAAAA);
                graphics.centeredText(this.font, numeral, nx + 13, ny + 9, textCol);
                if (mouseX >= nx && mouseX < nx + 26 && mouseY >= ny && mouseY < ny + 26) {
                    hoveredTooltip = arcaneFundamentals$buildNodeTooltip(
                            ench, lvl, unlocked, compatible, familyUnlocked, reqTier, providedTier, baseXp, catalystXp, totalXp, gear
                    );
                }
            }
        }
        // Native Minecraft recessed scrollbar track & thumb
        int trackX = inX + INSIDE_W - 8;
        int trackY = inY + 2;
        int trackH = INSIDE_H - 4;
        graphics.fill(trackX, trackY, trackX + 6, trackY + trackH, 0xAA111116);
        graphics.outline(trackX, trackY, 6, trackH, 0xFF555566);
        if (maxScroll > 0) {
            int thumbH = 27;
            int thumbY = trackY + Math.round(((float) this.arcaneFundamentals$scrollOffset / maxScroll) * (trackH - thumbH));
            graphics.blitSprite(GuiPipeline.TEXTURED, SCROLLER_SPRITE, trackX, thumbY, 6, thumbH);
        }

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
        lines.add(Component.literal("Requires Tier " + reqTier + "+ Catalyst")
                .withStyle(providedTier >= reqTier ? ChatFormatting.GRAY : ChatFormatting.RED));
        lines.add(Component.literal("Cost: " + totalXp + " XP")
                .withStyle(ChatFormatting.GOLD));
        return lines;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.isLeftMouse() && this.menu instanceof ArcaneEnchantmentMenu arcaneMenu) {
            int inX = this.leftPos + WIN_OFFSET_X + INSIDE_X;
            int inY = this.topPos + WIN_OFFSET_Y + INSIDE_Y;
            double mx = event.x();
            double my = event.y();

            if (mx >= inX && mx < inX + INSIDE_W && my >= inY && my < inY + INSIDE_H) {
                List<Holder<Enchantment>> list = arcaneMenu.arcaneFundamentals$getEligibleEnchantments();
                int maxScroll = Math.max(0, list.size() - VISIBLE_ROWS);
                int scrollX = inX + INSIDE_W - 11;

                if (mx >= scrollX && maxScroll > 0) {
                    if (my < inY + INSIDE_H / 2.0 && this.arcaneFundamentals$scrollOffset > 0) {
                        this.arcaneFundamentals$scrollOffset--;
                        return true;
                    }
                    if (my >= inY + INSIDE_H / 2.0 && this.arcaneFundamentals$scrollOffset < maxScroll) {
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
                        int nodeStartX = inX + 124;
                        int stepX = 29;
                        int ny = inY + 5 + vis * ROW_HEIGHT + 2;

                        for (int lvl = 1; lvl <= maxLvl; lvl++) {
                            int nx = nodeStartX + (lvl - 1) * stepX;
                            if (mx >= nx && mx < nx + 26 && my >= ny && my < ny + 26) {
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
        int inX = this.leftPos + WIN_OFFSET_X + INSIDE_X;
        int inY = this.topPos + WIN_OFFSET_Y + INSIDE_Y;
        if (mouseX >= inX && mouseX < inX + INSIDE_W && mouseY >= inY && mouseY < inY + INSIDE_H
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