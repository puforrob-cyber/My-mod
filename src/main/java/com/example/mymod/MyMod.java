package com.example.mymod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class MyMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Open Menu", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (key.consumeClick()) {
                if (client.screen == null) client.setScreen(new Menu());
            }
        });
    }

    static class Menu extends Screen {
        Menu() {
            super(Component.literal("Menu"));
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            int w = 240, h = 160, r = 10;
            int x = (width - w) / 2, y = (height - h) / 2;
            for (int row = 0; row < h; row++) {
                int edge = Math.min(row, h - 1 - row);
                int cut = 0;
                if (edge < r) {
                    double d = r - edge - 0.5;
                    cut = (int) Math.round(r - Math.sqrt(r * r - d * d));
                }
                g.fill(x + cut, y + row, x + w - cut, y + row + 1, 0xFF000000);
            }
        }

        @Override
        public boolean keyPressed(KeyEvent event) {
            if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) {
                onClose();
                return true;
            }
            return super.keyPressed(event);
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }
    }
}
