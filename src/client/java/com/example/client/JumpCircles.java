package com.example.client;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

public class JumpCircles {

    private boolean enabled = true;
    private boolean wasOnGround = true;

    private static class Ring {
        final double x, y, z;
        int age;
        final int maxAge = 15;
        Ring(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
    }

    private final List<Ring> activeRings = new ArrayList<>();

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean e) { this.enabled = e; }
    public void toggle() { this.enabled = !this.enabled; }

    public void onTick(Minecraft mc) {
        if (!enabled || mc.player == null || mc.level == null) return;

        Player player = mc.player;
        boolean onGround = player.onGround();

        // Если игрок был на земле и прыгнул (движение вверх > 0.1)
        if (wasOnGround && !onGround && player.getDeltaMovement().y > 0.1) {
            activeRings.add(new Ring(player.getX(), player.getY() + 0.1, player.getZ()));
        }
        wasOnGround = onGround;

        // Удаляем старые кольца
        activeRings.removeIf(ring -> ++ring.age > ring.maxAge);
    }

    public void renderWorld(LevelRenderContext context) {
        if (!enabled || activeRings.isEmpty()) return;
        var level = Minecraft.getInstance().level;
        if (level == null) return;

        for (Ring ring : activeRings) {
            double progress = (double) ring.age / ring.maxAge;
            // Кольцо расширяется от 0.4 до 1.6 блоков
            double radius = 0.4 + progress * 1.2;
            int points = 28;

            for (int i = 0; i < points; i++) {
                double angle = 2 * Math.PI * i / points;
                double dx = Math.cos(angle) * radius;
                double dz = Math.sin(angle) * radius;
                
                // Спавним светящуюся частицу
                level.addParticle(ParticleTypes.END_ROD,
                        ring.x + dx, ring.y, ring.z + dz,
                        0, 0.01, 0);
            }
        }
    }
}
