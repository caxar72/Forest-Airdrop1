package com.caxar72.forestdrop.client;

import com.caxar72.forestdrop.ForestAirdrop;
import com.caxar72.forestdrop.house.ForestHouseBlock;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class ForestAirdropClient implements ClientModInitializer {
    private static KeyBinding houseMenuKey;

    @Override
    public void onInitializeClient() {
        net.minecraft.client.gui.screen.ingame.HandledScreens.register(ForestAirdrop.BARREL_SCREEN, ForestAirdropScreen::new);
        houseMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.forest_airdrop.house_menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G,
            KeyBinding.Category.create(Identifier.of(ForestAirdrop.MOD_ID, "controls"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (houseMenuKey.wasPressed()) {
                if (client.player == null || client.world == null || client.currentScreen != null) continue;
                HitResult hit = client.crosshairTarget;
                if (!(hit instanceof BlockHitResult blockHit)) continue;
                BlockPos pos = blockHit.getBlockPos();
                if (!client.world.getBlockState(pos).isOf(ForestAirdrop.FOREST_HOUSE)) continue;
                if (client.player.squaredDistanceTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) > 64.0) continue;
                int level = client.world.getBlockState(pos).get(ForestHouseBlock.LEVEL);
                client.setScreen(new ForestHouseScreen(pos, level));
            }
        });
    }
}
