package com.example.client;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;

public class JumpCircles {

    private boolean enabled = true;
    private boolean wasOnGround = true;

    // Храним активные кольца для плавного расширения
    private static class Ring {
        final double x, y, z;
        int age;
        final int maxAge = 15; // тиков
        Ring(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
    }

    private final java.util.List<Ring> activeRings = new java.util.ArrayList<>();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean e) { this.enabled = e; }
    public void toggle() { this.enabled = !this.enabled; }

    /** Вызывается каждый клиентский тик из ExampleModClient. */
    public void onTick(Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null) return;

        Player player = mc.player;
        boolean onGround = player.onGround();

        if (wasOnGround && !onGround && player.getDeltaMovement().y > 0.1) {
            activeRings.add(new Ring(player.getX(), player.getY() + 0.1, player.getZ()));
        }
        wasOnGround = onGround;

        // Стареющие кольца
        activeRings.removeIf(ring -> ++ring.age > ring.maxAge);
    }

    /** Вызывается из WorldRenderEvents.AFTER_ENTITIES — совместимо с Sodium (только частицы). */
    public void renderWorld(WorldRenderContext context) {
        if (!enabled || activeRings.isEmpty()) return;
        var level = Minecraft.getInstance().level;
        if (level == null) return;

        for (Ring ring : activeRings) {
            double progress = (double) ring.age / ring.maxAge;
            double radius = 0.4 + progress * 1.2; // плавное расширение
            int points = 28;

            for (int i = 0; i < points; i++) {
                double angle = 2 * Math.PI * i / points;
                double dx = Math.cos(angle) * radius;
                double dz = Math.sin(angle) * radius;
                // END_ROD даёт неоновое свечение; частицы Sodium рендерит корректно
                level.addParticle(ParticleTypes.END_ROD,
                        ring.x + dx, ring.y, ring.z + dz,
                        0, 0.01, 0);
            }
        }
    }
}
