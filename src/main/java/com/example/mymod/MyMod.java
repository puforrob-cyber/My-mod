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
        static final int BG = 0xFF1C1C1E;
        static final int PANEL = 0xFF202022;
        static final int BORDER = 0xFF3C3C40;
        static final int GRAY = 0xFF6E6E73;
        static final int WHITE = 0xFFFFFFFF;

        Menu() {
            super(Component.literal("Menu"));
        }

        static void round(GuiGraphics g, int x, int y, int w, int h, int r, int color) {
            r = Math.min(r, Math.min(w, h) / 2);
            for (int row = 0; row < h; row++) {
                int edge = Math.min(row, h - 1 - row);
                int cut = 0;
                if (edge < r) {
                    double d = r - edge - 0.5;
                    cut = (int) Math.round(r - Math.sqrt(r * r - d * d));
                }
                g.fill(x + cut, y + row, x + w - cut, y + row + 1, color);
            }
        }

        static void box(GuiGraphics g, int x, int y, int w, int h, int r, int fill, int border) {
            round(g, x, y, w, h, r, border);
            round(g, x + 1, y + 1, w - 2, h - 2, Math.max(r - 1, 0), fill);
        }

        void text(GuiGraphics g, String s, int x, int y, int color) {
            g.drawString(font, s, x, y, color, false);
        }

        void centered(GuiGraphics g, String s, int cx, int y, int color) {
            text(g, s, cx - font.width(s) / 2, y, color);
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            g.fill(0, 0, width, height, 0x88000000);

            int w = Math.min(width - 20, 400);
            int h = Math.min(height - 20, 220);
            int x = (width - w) / 2, y = (height - h) / 2;
            int p = 6;
            round(g, x, y, w, h, 12, BG);

            // левая колонка
            int sw = w * 22 / 100;
            box(g, x + p, y + p, sw, h - 2 * p, 10, PANEL, BORDER);
            int scx = x + p + sw / 2;
            int cy = y + p + 30;
            centered(g, "Основные", scx, cy, GRAY);
            cy += 14;
            String[] cats = {"Movement", "Render", "Player", "Misc", "Util"};
            for (int i = 0; i < cats.length; i++) {
                boolean sel = i == 0;
                if (sel) g.fill(x + p + 8, cy + 3, x + p + 11, cy + 6, WHITE);
                text(g, cats[i], x + p + 16, cy, sel ? WHITE : GRAY);
                cy += 14;
            }
            cy += 6;
            centered(g, "Другие", scx, cy, GRAY);
            cy += 14;
            String[] other = {"Themes", "Configs"};
            for (String s : other) {
                text(g, s, x + p + 16, cy, GRAY);
                cy += 14;
            }

            // верхняя полоса
            int tx = x + 2 * p + sw;
            int tw = w - sw - 3 * p;
            box(g, tx, y + p, tw, 26, 10, PANEL, BORDER);
            text(g, "Movement", tx + 10, y + p + 9, GRAY);
            int bw = 90;
            box(g, tx + tw - bw - 6, y + p + 5, bw, 16, 6, 0xFF1A1A1C, BORDER);
            text(g, "Search Modules...", tx + tw - bw, y + p + 9, 0xFF8E8E93);

            // список модулей и настройки
            int cy0 = y + 2 * p + 26;
            int ch = y + h - p - cy0;
            int lw = (tw - p) * 2 / 5;
            box(g, tx, cy0, lw, ch, 8, PANEL, BORDER);
            centered(g, "Пока нет модулей", tx + lw / 2, cy0 + ch / 2 - 4, GRAY);
            int rx = tx + lw + p;
            int rw = tw - lw - p;
            box(g, rx, cy0, rw, ch, 8, PANEL, BORDER);
            centered(g, "Выбери модуль", rx + rw / 2, cy0 + ch / 2 - 4, GRAY);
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
