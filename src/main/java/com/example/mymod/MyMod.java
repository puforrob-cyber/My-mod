package com.example.mymod;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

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
        static final int GREEN = 0xFF34C759;
        static final int OFF = 0xFF3A3A3C;

        static final String[] CATS = {"Movement", "Render", "Player", "Misc", "Util"};
        static final String[][] MODS = {
                {"Пример 1", "Пример 2"},
                {"FPS", "Coords"},
                {"Пример 1", "Пример 2"},
                {"Пример 1", "Пример 2"},
                {"Пример 1", "Пример 2"}
        };
        static final boolean[][] ON = new boolean[5][2];
        static int selCat = 0;
        static int selMod = 0;
        static String query = "";

        EditBox searchBox;

        // геометрия (считается в layout, используется при кликах)
        int x, y, w, h, p, sw, tx, tw, cy0, ch, lw, rx, rw, catY0;

        Menu() {
            super(Component.literal("Menu"));
        }

        @Override
        protected void init() {
            searchBox = new EditBox(font, 0, 0, 80, 10, Component.literal("Search"));
            searchBox.setBordered(false);
            searchBox.setMaxLength(20);
            searchBox.setHint(Component.literal("Search Modules..."));
            searchBox.setValue(query);
            searchBox.setResponder(s -> query = s);
            addRenderableWidget(searchBox);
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

        static void toggle(GuiGraphics g, int x, int y, boolean on) {
            round(g, x, y, 22, 10, 5, on ? GREEN : OFF);
            int kx = on ? x + 13 : x + 1;
            round(g, kx, y + 1, 8, 8, 4, WHITE);
        }

        void text(GuiGraphics g, String s, int px, int py, int color) {
            g.drawString(font, s, px, py, color, false);
        }

        void centered(GuiGraphics g, String s, int cx, int py, int color) {
            text(g, s, cx - font.width(s) / 2, py, color);
        }

        void layout() {
            w = Math.min(width - 20, 400);
            h = Math.min(height - 20, 220);
            x = (width - w) / 2;
            y = (height - h) / 2;
            p = 6;
            sw = w * 22 / 100;
            tx = x + 2 * p + sw;
            tw = w - sw - 3 * p;
            cy0 = y + 2 * p + 26;
            ch = y + h - p - cy0;
            lw = (tw - p) * 2 / 5;
            rx = tx + lw + p;
            rw = tw - lw - p;
            catY0 = y + p + 30 + 14;
        }

        // что показывать в списке: текущая категория или результаты поиска
        List<int[]> entries() {
            List<int[]> list = new ArrayList<>();
            String q = query.trim().toLowerCase();
            int max = Math.max(1, (ch - 12) / 22);
            for (int c = 0; c < CATS.length; c++) {
                if (q.isEmpty() && c != selCat) continue;
                for (int m = 0; m < MODS[c].length; m++) {
                    if (q.isEmpty() || MODS[c][m].toLowerCase().contains(q)) {
                        if (list.size() < max) list.add(new int[]{c, m});
                    }
                }
            }
            return list;
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
            layout();
            g.fill(0, 0, width, height, 0x88000000);
            round(g, x, y, w, h, 12, BG);

            // левая колонка
            box(g, x + p, y + p, sw, h - 2 * p, 10, PANEL, BORDER);
            int scx = x + p + sw / 2;
            centered(g, "Основные", scx, y + p + 30, GRAY);
            boolean searching = !query.trim().isEmpty();
            for (int i = 0; i < CATS.length; i++) {
                int ry = catY0 + i * 14;
                boolean sel = i == selCat && !searching;
                if (sel) g.fill(x + p + 8, ry + 3, x + p + 11, ry + 6, WHITE);
                text(g, CATS[i], x + p + 16, ry, sel ? WHITE : GRAY);
            }
            int cy = catY0 + CATS.length * 14 + 6;
            centered(g, "Другие", scx, cy, GRAY);
            cy += 14;
            text(g, "Themes", x + p + 16, cy, GRAY);
            text(g, "Configs", x + p + 16, cy + 14, GRAY);

            // верхняя полоса
            box(g, tx, y + p, tw, 26, 10, PANEL, BORDER);
            text(g, searching ? "Поиск" : CATS[selCat], tx + 10, y + p + 9, GRAY);
            int bw = 100;
            int bx = tx + tw - bw - 6;
            box(g, bx, y + p + 5, bw, 16, 6, 0xFF1A1A1C, BORDER);
            searchBox.setX(bx + 5);
            searchBox.setY(y + p + 9);
            searchBox.setWidth(bw - 10);
            searchBox.render(g, mouseX, mouseY, delta);

            // список модулей
            box(g, tx, cy0, lw, ch, 8, PANEL, BORDER);
            List<int[]> list = entries();
            if (list.isEmpty()) {
                centered(g, "Ничего не найдено", tx + lw / 2, cy0 + ch / 2 - 4, GRAY);
            }
            for (int i = 0; i < list.size(); i++) {
                int c = list.get(i)[0];
                int m = list.get(i)[1];
                int my = cy0 + 6 + i * 22;
                boolean sel = c == selCat && m == selMod;
                if (sel) box(g, tx + 4, my, lw - 8, 18, 6, 0xFF2A2A2D, BORDER);
                text(g, MODS[c][m], tx + 10, my + 5, ON[c][m] || sel ? WHITE : GRAY);
                toggle(g, tx + lw - 32, my + 4, ON[c][m]);
            }

            // правая панель
            box(g, rx, cy0, rw, ch, 8, PANEL, BORDER);
            text(g, MODS[selCat][selMod], rx + 10, cy0 + 10, WHITE);
            text(g, "Модуль пока без настроек", rx + 10, cy0 + 22, GRAY);
            boolean on = ON[selCat][selMod];
            box(g, rx + 10, cy0 + 40, rw - 20, 18, 6, on ? 0xFF1F3A28 : 0xFF2A2A2D, on ? GREEN : BORDER);
            centered(g, on ? "Включено" : "Выключено", rx + rw / 2, cy0 + 45, on ? GREEN : GRAY);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            if (event.button() == 0) {
                layout();
                int mx = (int) event.x();
                int my = (int) event.y();

                // клик по полю поиска отдаём самому полю
                int bw = 100;
                int bx = tx + tw - bw - 6;
                boolean onSearch = mx >= bx && mx <= bx + bw && my >= y + p + 5 && my <= y + p + 21;
                if (onSearch) {
                    return super.mouseClicked(event, doubleClick);
                }
                searchBox.setFocused(false);

                // категории
                for (int i = 0; i < CATS.length; i++) {
                    int ry = catY0 + i * 14;
                    if (mx >= x + p + 4 && mx <= x + p + sw - 4 && my >= ry - 2 && my <= ry + 11) {
                        selCat = i;
                        selMod = 0;
                        searchBox.setValue("");
                        return true;
                    }
                }

                // модули
                List<int[]> list = entries();
                for (int i = 0; i < list.size(); i++) {
                    int ry = cy0 + 6 + i * 22;
                    if (mx >= tx + 4 && mx <= tx + lw - 4 && my >= ry && my <= ry + 18) {
                        int c = list.get(i)[0];
                        int m = list.get(i)[1];
                        selCat = c;
                        selMod = m;
                        if (mx >= tx + lw - 36) ON[c][m] = !ON[c][m];
                        return true;
                    }
                }

                // большая кнопка справа
                if (mx >= rx + 10 && mx <= rx + rw - 10 && my >= cy0 + 40 && my <= cy0 + 58) {
                    ON[selCat][selMod] = !ON[selCat][selMod];
                    return true;
                }
            }
            return super.mouseClicked(event, doubleClick);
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
