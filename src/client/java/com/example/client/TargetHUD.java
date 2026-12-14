package com.example.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class TargetHUD extends Module {
    // Позиция на экране (можно двигать мышкой)
    public float x = 150, y = 150;
    
    // Размеры карточки
    public static final int WIDTH = 140;
    public static final int HEIGHT = 40;

    private LivingEntity target;
    private float displayHealth = 0;

    public TargetHUD() {
        super("TargetHUD");
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        // Проверяем, на кого мы смотрим
        if (mc.crosshairPickEntity instanceof LivingEntity living && living != mc.player) {
            target = living;
        } 
        // Или кого мы только что ударили (в 1.20+ есть метод getLastHurtMob)
        else if (mc.player.getLastHurtMob() instanceof LivingEntity living && living != mc.player) {
            target = living;
        }

        // Сбрасываем цель, если она мертва или далеко
        if (target != null && (!target.isAlive() || target.isRemoved() || mc.player.distanceTo(target) > 15)) {
            target = null;
        }

        // Плавная анимация полоски здоровья
        if (target != null) {
            float targetHealth = target.getHealth();
            displayHealth += (targetHealth - displayHealth) * 0.15f;
        }
    }

    @Override
    public void onRenderHud(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        LivingEntity renderTarget = target;
        boolean isPreview = mc.gui.screen() instanceof ClickGuiScreen;

        // В режиме предпросмотра (когда открыто меню) показываем на самого игрока
        if (isPreview) {
            renderTarget = mc.player;
            displayHealth = mc.player.getHealth(); 
        }

        if (renderTarget == null) return;

        int ix = (int) x;
        int iy = (int) y;

        // 1. Glassmorphism Фон
        int bgColor = 0xAA111111;
        int borderColor = 0x33FFFFFF;
        
        graphics.fill(ix, iy, ix + WIDTH, iy + HEIGHT, bgColor);
        
        // Рамка
        graphics.fill(ix, iy, ix + WIDTH, iy + 1, borderColor);
        graphics.fill(ix, iy + HEIGHT - 1, ix + WIDTH, iy + HEIGHT, borderColor);
        graphics.fill(ix, iy, ix + 1, iy + HEIGHT, borderColor);
        graphics.fill(ix + WIDTH - 1, iy, ix + WIDTH, iy + HEIGHT, borderColor);

        // 2. Имя цели
        String name = renderTarget.getName().getString();
        graphics.text(mc.font, name, ix + 6, iy + 6, 0xFFFFFFFF, true);

        // 3. Текст HP и дистанции
        float hp = renderTarget.getHealth();
        String hpText = String.format("%.1f HP", hp);
        graphics.text(mc.font, hpText, ix + 6, iy + 18, 0xFFAAAAAA, true);

        float dist = mc.player.distanceTo(renderTarget);
        String distText = String.format("%.1f m", dist);
        graphics.text(mc.font, distText, ix + WIDTH - mc.font.width(distText) - 6, iy + 18, 0xFFAAAAAA, true);

        // 4. Полоска здоровья с неоновым градиентом
        int barX = ix + 6;
        int barY = iy + 32;
        int barWidth = WIDTH - 12;
        int barHeight = 4;

        // Фон полоски
        graphics.fill(barX, barY, barX + barWidth, barY + barHeight, 0xFF222222);

        // Заполненная часть
        float maxHealth = renderTarget.getMaxHealth();
        float hpPercent = Math.min(1.0f, Math.max(0.0f, displayHealth / maxHealth));
        int currentBarWidth = (int) (barWidth * hpPercent);

        if (currentBarWidth > 0) {
            // Неоновый цвет: меняется от красного к желтому, затем к зеленому
            int healthColor;
            if (hpPercent > 0.5f) {
                healthColor = 0xFF00FF88; // Неоново-зеленый
            } else if (hpPercent > 0.2f) {
                healthColor = 0xFFFFAA00; // Оранжевый
            } else {
                healthColor = 0xFFFF0000; // Красный
            }
            
            graphics.fill(barX, barY, barX + currentBarWidth, barY + barHeight, healthColor);
            // Блик для объема
            graphics.fill(barX, barY, barX + currentBarWidth, barY + 1, 0x88FFFFFF);
        }
    }
}
