package com.futuretech.client;

import com.futuretech.block.GeneratorType;
import com.futuretech.menu.GeneratorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GeneratorScreen extends AbstractContainerScreen<GeneratorMenu> {
    public GeneratorScreen(GeneratorMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = 72;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;

        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1F2933);
        g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF2D3748);
        g.fill(x + 4, y + 16, x + imageWidth - 4, y + 70, 0xFF171E26);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(g, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(g, x + 7 + col * 18, y + 141);
        }

        g.fill(x + 14, y + 18, x + 30, y + 68, 0xFF0D1117);
        int max = menu.getMaxEnergyStored();
        int stored = menu.getEnergyStored();
        int barHeight = max > 0 ? (int) ((stored * 48L) / max) : 0;
        if (barHeight > 0) {
            g.fill(x + 15, y + 67 - barHeight, x + 29, y + 67, 0xFF00E5FF);
        }

        GeneratorType type = menu.getGeneratorType();
        if (type.usesFuelSlot()) {
            drawSlotBox(g, x + 79, y + 34);
            g.fill(x + 56, y + 36, x + 70, y + 50, 0xFF0D1117);
            int flame = (menu.getBurnProgress() * 12) / 1000;
            if (flame > 0) {
                g.fill(x + 57, y + 49 - flame, x + 69, y + 49, 0xFFFF9800);
            }
        }

        if (type.hasHeat()) {
            g.fill(x + 146, y + 18, x + 162, y + 68, 0xFF0D1117);
            int heatPct = menu.getHeatPercent();
            int heatHeight = (heatPct * 48) / 100;
            int heatColor = heatPct >= 80 ? 0xFFFF1744 : (heatPct >= 50 ? 0xFFFF9100 : 0xFF76FF03);
            if (heatHeight > 0) {
                g.fill(x + 147, y + 67 - heatHeight, x + 161, y + 67, heatColor);
            }
        }

        int textX = type.usesFuelSlot() ? x + 102 : x + 38;
        g.drawString(font, Component.translatable("gui.futuretech.output", menu.getOutputPerTick()),
                textX, y + 22, 0xFF00E5FF, false);
        g.drawString(font, menu.getEnergyPercent() + "%",
                textX, y + 34, 0xFFFFFFFF, false);
        if (type.hasHeat()) {
            g.drawString(font, Component.translatable("gui.futuretech.heat", menu.getHeatPercent()),
                    textX, y + 46, 0xFFFFB74D, false);
        } else {
            g.drawString(font, Component.translatable("gui.futuretech.hint." + type.getId()),
                    x + 38, y + 57, 0xFF90A4AE, false);
        }
    }

    private void drawSlotBox(GuiGraphics g, int sx, int sy) {
        g.fill(sx, sy, sx + 18, sy + 18, 0xFF0F1419);
        g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xFF3A4654);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, this.title, this.titleLabelX, this.titleLabelY, 0xFFE2E8F0, false);
        g.drawString(font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFFCBD5E1, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        if (isHovering(14, 18, 16, 50, mouseX, mouseY)) {
            g.renderTooltip(font, Component.translatable("tooltip.futuretech.energy",
                    menu.getEnergyStored(), menu.getMaxEnergyStored(), menu.getEnergyPercent()), mouseX, mouseY);
        }
        if (menu.getGeneratorType().hasHeat() && isHovering(146, 18, 16, 50, mouseX, mouseY)) {
            g.renderTooltip(font, Component.translatable("tooltip.futuretech.heat",
                    menu.getHeatPercent()), mouseX, mouseY);
        }
    }
}
