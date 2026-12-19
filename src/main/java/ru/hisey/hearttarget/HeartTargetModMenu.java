package ru.hisey.hearttarget;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class HeartTargetModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return DaeHeartScreen::new;
    }

    private static class DaeHeartScreen extends Screen {
        private final Screen parent;
        private final Config config;

        protected DaeHeartScreen(Screen parent) {
            super(Text.literal("DaeHeart — Target HUD"));
            this.parent = parent;
            this.config = HeartTargetIndicator.getConfig();
        }

        @Override
        protected void init() {
            int center = width / 2;
            int y = height / 4;

            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Размер: " + config.scale),
                    button -> {
                        config.scale += 0.25f;
                        if (config.scale > 3.0f) config.scale = 0.5f;
                        config.save();
                        refreshScreen();
                    }
            ).dimensions(center - 100, y, 200, 20).build());

            y += 25;

            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Прозрачность: " + config.alpha),
                    button -> {
                        config.alpha -= 0.1f;
                        if (config.alpha < 0.1f) config.alpha = 1.0f;
                        config.save();
                        refreshScreen();
                    }
            ).dimensions(center - 100, y, 200, 20).build());

            y += 25;

            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Положение X: " + config.offsetX),
                    button -> {
                        config.offsetX += 5;
                        if (config.offsetX > 100) config.offsetX = -100;
                        config.save();
                        refreshScreen();
                    }
            ).dimensions(center - 100, y, 200, 20).build());

            y += 25;

            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Положение Y: " + config.offsetY),
                    button -> {
                        config.offsetY += 5;
                        if (config.offsetY > 100) config.offsetY = -100;
                        config.save();
                        refreshScreen();
                    }
            ).dimensions(center - 100, y, 200, 20).build());

            y += 35;

            addDrawableChild(ButtonWidget.builder(
                    Text.literal("Сохранить и выйти"),
                    button -> close()
            ).dimensions(center - 100, y, 200, 20).build());
        }

        private void refreshScreen() {
            if (client != null) {
                client.setScreen(new DaeHeartScreen(parent));
            }
        }

        @Override
        public void close() {
            config.save();
            if (client != null) {
                client.setScreen(parent);
            }
        }

        @Override
        public boolean shouldPause() {
            return false;
        }
    }
}
