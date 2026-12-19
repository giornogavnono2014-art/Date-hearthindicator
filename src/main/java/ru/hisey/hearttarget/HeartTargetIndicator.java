
package ru.hisey.hearttarget;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.ProjectileUtil;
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

    private static void render(DrawContext context, Object tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null || client.world == null
                || client.options.hudHidden) {
            return;
        }

        if (!(client.crosshairTarget instanceof EntityHitResult hit)) {
            targetId = null;
            previousHealth = -1;
            return;
        }

        Entity entity = hit.getEntity();
        if (!(entity instanceof LivingEntity target)
                || !target.isAlive()) {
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

        if (System.currentTimeMillis() > visibleUntil) {
            return;
        }

        drawHearts(context, target);
    }

    private static void drawHearts(DrawContext context,
                                   LivingEntity target) {
        MinecraftClient client = MinecraftClient.getInstance();

        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();

        float scale = config.scale;
        int heartSize = Math.round(9 * scale);
        int spacing = Math.max(1, Math.round(1 * scale));

        int health = Math.max(0, (int) Math.ceil(target.getHealth()));
        int absorption = Math.max(0,
                (int) Math.ceil(target.getAbsorptionAmount()));

        int hearts = (int) Math.ceil(target.getMaxHealth() / 2.0f);
        int absorptionHearts = (int) Math.ceil(absorption / 2.0f);

        int totalWidth = Math.min(10, hearts + absorptionHearts)
                * (heartSize + spacing);

        int startX = screenWidth / 2 + config.offsetX - totalWidth / 2;
        int startY = screenHeight / 2 + config.offsetY;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(startX, startY);

        int index = 0;

        for (int i = 0; i < hearts; i++) {
            boolean full = health >= (i + 1) * 2;
            boolean half = !full && health > i * 2;

            if (!full && !half) continue;

            int x = index * (heartSize + spacing);
            Identifier texture = full ? FULL : HALF;

            context.setShaderColor(
                    config.normalRed * config.brightness,
                    config.normalGreen * config.brightness,
                    config.normalBlue * config.brightness,
                    config.alpha
            );

            context.drawGuiTexture(texture, x, 0, heartSize, heartSize);
            index++;
        }

        for (int i = 0; i < absorptionHearts; i++) {
            int x = index * (heartSize + spacing);
            boolean full = absorption >= (i + 1) * 2;

            context.setShaderColor(
                    config.absorptionRed * config.brightness,
                    config.absorptionGreen * config.brightness,
                    config.absorptionBlue * config.brightness,
                    config.alpha
            );

            context.drawGuiTexture(
                    full ? ABSORB_FULL : ABSORB_HALF,
                    x, 0, heartSize, heartSize
            );
            index++;
        }

        context.setShaderColor(1, 1, 1, 1);
        context.getMatrices().popMatrix();
    }
}
