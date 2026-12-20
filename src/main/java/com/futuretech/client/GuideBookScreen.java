package com.futuretech.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public class GuideBookScreen extends Screen {
    private static final int TOTAL_PAGES = 5;
    private int page = 0;
    private Button prevBtn;
    private Button nextBtn;

    public GuideBookScreen() {
        super(Component.translatable("item.futuretech.guide_book"));
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int cy = this.height / 2;

        prevBtn = addRenderableWidget(Button.builder(Component.literal("<"), b -> {
            if (page > 0) page--;
            updateButtons();
        }).bounds(cx - 105, cy + 72, 24, 20).build());

        nextBtn = addRenderableWidget(Button.builder(Component.literal(">"), b -> {
            if (page < TOTAL_PAGES - 1) page++;
            updateButtons();
        }).bounds(cx + 81, cy + 72, 24, 20).build());

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(cx - 35, cy + 72, 70, 20).build());

        updateButtons();
    }

    private void updateButtons() {
        prevBtn.active = page > 0;
        nextBtn.active = page < TOTAL_PAGES - 1;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g, mouseX, mouseY, partialTick);

        int w = 230;
        int h = 196;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        g.fill(x, y, x + w, y + h, 0xFF0F172A);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFF1E293B);
        g.fill(x + 6, y + 24, x + w - 6, y + 25, 0xFF00E5FF);

        Component pageTitle = Component.translatable("book.futuretech.page" + page + ".title");
        g.drawString(font, pageTitle, x + 12, y + 10, 0xFF00E5FF, false);

        String pageNum = (page + 1) + "/" + TOTAL_PAGES;
        g.drawString(font, pageNum, x + w - 12 - font.width(pageNum), y + 10, 0xFF94A3B8, false);

        Component body = Component.translatable("book.futuretech.page" + page + ".body");
        List<FormattedCharSequence> lines = font.split(body, w - 24);
        int lineY = y + 32;
        for (FormattedCharSequence line : lines) {
            g.drawString(font, line, x + 12, lineY, 0xFFE2E8F0, false);
            lineY += 11;
        }

        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
