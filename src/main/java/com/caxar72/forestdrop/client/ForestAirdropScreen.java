package com.caxar72.forestdrop.client;

import com.caxar72.forestdrop.ForestAirdropScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

public class ForestAirdropScreen extends HandledScreen<ForestAirdropScreenHandler> {
    private long openedAt;
    private float animation;
    private boolean upgradesOpen = true;

    public ForestAirdropScreen(ForestAirdropScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 420;
        this.backgroundHeight = 300;
        this.playerInventoryTitleY = 224;
        this.titleX = 12;
        this.titleY = -30;
    }

    @Override
    protected void init() {
        super.init();
        openedAt = System.currentTimeMillis();
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        float t = Math.min(1.0f, (System.currentTimeMillis() - openedAt) / 320.0f);
        animation += (t - animation) * 0.22f;

        // Full-screen forest ambience and soft vignette.
        context.fill(0, 0, width, height, 0xD9081712);
        context.fill(0, 0, width, height / 3, 0x180D3A25);
        context.fill(0, height * 2 / 3, width, height, 0x26040B08);

        int x = (width - backgroundWidth) / 2;
        int y = (height - backgroundHeight) / 2 + (int) ((1.0f - animation) * 18);
        int alpha = (int) (235 * animation);
        int panel = (alpha << 24) | 0x10251B;
        int inner = (alpha << 24) | 0x193828;
        context.fill(x - 3, y - 3, x + backgroundWidth + 3, y + backgroundHeight + 3, 0x8838A85C);
        context.fill(x, y, x + backgroundWidth, y + backgroundHeight, panel);
        context.fill(x + 2, y + 2, x + backgroundWidth - 2, y + backgroundHeight - 2, inner);
        context.fill(x + 12, y + 12, x + backgroundWidth - 12, y + 15, 0xFF67C77D);

        // Decorative moss strip.
        for (int i = 0; i < 42; i++) {
            int mx = x + 12 + i * 9;
            int mh = 3 + (i * 7 % 8);
            context.fill(mx, y + 15, mx + 8, y + 15 + mh, 0xFF356D3D);
        }

        // Main inventory section.
        context.fill(x + 12, y + 36, x + 206, y + 276, 0xB90B1B14);
        context.fill(x + 216, y + 36, x + 408, y + 276, 0xB90B1B14);
        context.fill(x + 12, y + 36, x + 206, y + 38, 0xFF4F9B62);
        context.fill(x + 216, y + 36, x + 408, y + 38, 0xFF4F9B62);

        context.drawText(textRenderer, Text.literal("ЛЕСНОЙ АИРДРОП"), x + 18, y + 22, 0xFFE7F8E9, false);
        context.drawText(textRenderer, Text.literal("ХРАНИЛИЩЕ НАХОДОК"), x + 20, y + 45, 0xFFA9DAB4, false);
        context.drawText(textRenderer, Text.literal("УЛУЧШЕНИЯ"), x + 228, y + 45, 0xFFA9DAB4, false);

        int level = handler.getLevel();
        drawUpgrade(context, x, y, 1, "ЖЕЛЕЗНОЕ СНАРЯЖЕНИЕ", "12 железных слитков", level, 1, mouseX, mouseY);
        drawUpgrade(context, x, y, 2, "АЛМАЗНОЕ СНАРЯЖЕНИЕ", "8 алмазов", level, 2, mouseX, mouseY);
        drawUpgrade(context, x, y, 3, "НЕЗЕРИТОВОЕ СНАРЯЖЕНИЕ", "4 незеритовых слитка", level, 3, mouseX, mouseY);

        context.drawText(textRenderer, Text.literal("Каждые 10 секунд бочка находит новый предмет."),
            x + 228, y + 190, 0xFF9CC7A5, false);
        context.drawText(textRenderer, Text.literal("Уровень тайника"), x + 228, y + 216, 0xFFB7DCC0, false);
        context.fill(x + 228, y + 232, x + 390, y + 240, 0xFF14291D);
        context.fill(x + 228, y + 232, x + 228 + (int) (162 * level / 3.0), y + 240, 0xFF69D987);
        context.drawText(textRenderer, Text.literal(level + " / 3"), x + 397, y + 230, 0xFFE2F5E5, false);
        context.drawText(textRenderer, Text.literal("СЛОТ 27 ЗАРЕЗЕРВИРОВАН"), x + 20, y + 170, 0xFF71967A, false);
    }

    private void drawUpgrade(DrawContext context, int x, int y, int tier,
                             String name, String cost, int current, int target, int mouseX, int mouseY) {
        int top = y + 64 + (tier - 1) * 42;
        boolean hover = mouseX >= x + 228 && mouseX <= x + 396 && mouseY >= top && mouseY <= top + 34;
        boolean done = current >= target;
        int color = done ? 0xFF28583B : hover ? 0xFF28513A : 0xFF193A2B;
        context.fill(x + 228, top, x + 396, top + 34, color);
        context.fill(x + 228, top, x + 231, top + 34, done ? 0xFF75FF9A : 0xFF4A9D63);
        context.drawText(textRenderer, Text.literal(name), x + 238, top + 5, 0xFFE0FFE6, false);
        context.drawText(textRenderer, Text.literal(done ? "УСТАНОВЛЕНО" : cost),
            x + 238, top + 19, done ? 0xFF8CFFAA : 0xFFB8D9BE, false);
    }

    @Override
    protected void drawForeground(DrawContext context, int mouseX, int mouseY) {
        // Slot labels are drawn in the full-screen background.
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            int x = (width - backgroundWidth) / 2;
            int y = (height - backgroundHeight) / 2;
            for (int tier = 1; tier <= 3; tier++) {
                int top = y + 64 + (tier - 1) * 42;
                if (click.x() >= x + 228 && click.x() <= x + 396
                    && click.y() >= top && click.y() <= top + 34) {
                    if (handler.getLevel() < tier && client != null && client.interactionManager != null) {
                        client.interactionManager.clickButton(handler.syncId, tier);
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }
}
