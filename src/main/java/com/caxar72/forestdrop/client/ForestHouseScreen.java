package com.caxar72.forestdrop.client;

import com.caxar72.forestdrop.network.HouseUpgradePayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class ForestHouseScreen extends Screen {
    private final BlockPos housePos;
    private final int level;

    public ForestHouseScreen(BlockPos pos, int level) {
        super(Text.literal("Лесной дом"));
        this.housePos = pos.toImmutable();
        this.level = level;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int top = height / 2 - 52;
        addDrawableChild(ButtonWidget.builder(Text.literal("Уровень 2 — расширение (16 железа)"), b -> upgrade(2))
            .dimensions(cx - 145, top, 290, 22).build()).active = level == 1;
        addDrawableChild(ButtonWidget.builder(Text.literal("Уровень 3 — второй этаж (12 алмазов)"), b -> upgrade(3))
            .dimensions(cx - 145, top + 28, 290, 22).build()).active = level == 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Уровень 4 — декор (8 незерита)"), b -> upgrade(4))
            .dimensions(cx - 145, top + 56, 290, 22).build()).active = level == 3;
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> close())
            .dimensions(cx - 60, top + 88, 120, 20).build());
    }

    private void upgrade(int target) {
        if (client != null && client.getNetworkHandler() != null) {
            ClientPlayNetworking.send(new HouseUpgradePayload(housePos, target));
            close();
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int cx = width / 2;
        context.fill(cx - 165, height / 2 - 85, cx + 165, height / 2 + 72, 0xE8202A20);
        context.drawCenteredTextWithShadow(textRenderer, title, cx, height / 2 - 76, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal("Текущий уровень: " + level + "/4"), cx, height / 2 - 61, 0xB8E6B0);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public boolean shouldPause() { return false; }
}
