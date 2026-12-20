package com.futuretech.client;

import com.futuretech.block.MachineType;
import com.futuretech.menu.MachineMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    public MachineScreen(MachineMenu menu, Inventory playerInventory, Component title) {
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

        MachineType type = menu.getMachineType();
        drawSlotBox(g, x + 55, y + (type.isDualInput() ? 23 : 34));
        if (type.isDualInput()) {
            drawSlotBox(g, x + 55, y + 45);
        }
        drawSlotBox(g, x + 115, y + 34);

        g.fill(x + 80, y + 39, x + 108, y + 47, 0xFF0D1117);
        int progWidth = (menu.getProgress() * 26) / menu.getMaxProgress();
        if (progWidth > 0) {
            int color = type.isCharger() ? 0xFF00E676 : 0xFFFFB74D;
            g.fill(x + 81, y + 40, x + 81 + progWidth, y + 46, color);
        }

        g.drawString(font, "-" + menu.getFePerTick() + " FE/t", x + 112, y + 20, 0xFFFF8A65, false);
        g.drawString(font, Component.translatable("gui.futuretech.hint." + type.getId()),
                x + 38, y + 58, 0xFF90A4AE, false);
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
    }
}
