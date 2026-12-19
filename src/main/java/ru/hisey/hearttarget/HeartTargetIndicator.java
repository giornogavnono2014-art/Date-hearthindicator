package ru.hisey.hearttarget;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;

import java.util.UUID;

public class HeartTargetIndicator implements ClientModInitializer {
    private static Config config;
    private static UUID targetId;
    private static float previousHealth = -1;
    private static long visibleUntil = 0;

    private static final Identifier FULL =
            Identifier.ofVanilla("hud/heart/full");
    private static final Identifier HALF =
            Identifier.ofVanilla("hud/heart/half");
    private static final Identifier ABSORB_FULL =
            Identifier.ofVanilla("hud/heart/absorbing/full");
    private static final Identifier ABSORB_HALF =
            Identifier.ofVanilla("hud/heart/absorbing/half");

    @Override
    public void onInitializeClient() {
        config = Config.load();
        HudRenderCallback.EVENT.register(HeartTargetIndicator::render);
    }

    public static Config getConfig() {
        return config;
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null
                || client.options.hudHidden) return;

        if (!(client.crosshairTarget instanceof EntityHitResult hit)) {
            targetId = null;
            previousHealth = -1;
            return;
        }

        Entity entity = hit.getEntity();

        if (!(entity instanceof LivingEntity target) || !target.isAlive()) {
            targetId = null;
            previousHealth = -1;
            return;
        }

        UUID id = target.getUuid();
        float health = target.getHealth();

        if (!id.equals(targetId)) {
            targetId = id;
            previousHealth = health;
            return;
        }

        if (previousHealth >= 0 && health < previousHealth) {
            visibleUntil = System.currentTimeMillis() + 3000;
        }

        previousHealth = health;

        if (System.currentTimeMillis() > visibleUntil) return;

        drawHearts(context, target);
    }

    private static void drawHearts(DrawContext context, LivingEntity target) {
        MinecraftClient client = MinecraftClient.getInstance();

        float scale = config.scale;
        int size = Math.round(9 * scale);
        int spacing = Math.max(1, Math.round(scale));

        int health = Math.max(0, (int) Math.ceil(target.getHealth()));
        int absorption = Math.max(0,
                (int) Math.ceil(target.getAbsorptionAmount()));

        int normalCount = (int) Math.ceil(target.getMaxHealth() / 2.0f);
        int absorptionCount = (int) Math.ceil(absorption / 2.0f);

        int count = Math.min(20, normalCount + absorptionCount);
        int totalWidth = count * (size + spacing);

        int startX = client.getWindow().getScaledWidth() / 2
                + config.offsetX - totalWidth / 2;
        int startY = client.getWindow().getScaledHeight() / 2
                + config.offsetY;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(startX, startY);

        int index = 0;

        for (int i = 0; i < normalCount; i++) {
            if (health <= i * 2) continue;

            boolean full = health >= (i + 1) * 2;

            RenderSystem.setShaderColor(
                    config.normalRed * config.brightness,
                    config.normalGreen * config.brightness,
                    config.normalBlue * config.brightness,
                    config.alpha
            );

            context.drawGuiTexture(
                    full ? FULL : HALF,
                    index * (size + spacing), 0, size, size
            );
            index++;
        }

        for (int i = 0; i < absorptionCount; i++) {
            if (absorption <= i * 2) continue;

            boolean full = absorption >= (i + 1) * 2;

            RenderSystem.setShaderColor(
                    config.absorptionRed * config.brightness,
                    config.absorptionGreen * config.brightness,
                    config.absorptionBlue * config.brightness,
                    config.alpha
            );

            context.drawGuiTexture(
                    full ? ABSORB_FULL : ABSORB_HALF,
                    index * (size + spacing), 0, size, size
            );
            index++;
        }

        RenderSystem.setShaderColor(1, 1, 1, 1);
        context.getMatrices().popMatrix();
    }
}
