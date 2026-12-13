package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class ExampleModClient implements ClientModInitializer {

    public static final String MOD_ID = "popavisuals";
    public static final Minecraft MC = Minecraft.getInstance();

    private static KeyMapping openGuiKey;
    public static JumpCircles jumpCircles;
    public static WatermarkHUD watermarkHUD;

    @Override
    public void onInitializeClient() {
        // 1. Клавиша Right Shift для открытия меню
        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.popavisuals.open_gui",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.popavisuals"
        ));

        // 2. Инициализация модулей
        jumpCircles = new JumpCircles();
        watermarkHUD = new WatermarkHUD();
        jumpCircles.setEnabled(true);   // включён по умолчанию
        watermarkHUD.setEnabled(true);  // включён по умолчанию

        // 3. Тик: открытие GUI
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                if (client.screen == null) {
                    client.gui.setScreen(new ClickGuiScreen());
                }
            }
            jumpCircles.onTick(client);
        });

        // 4. HUD: Watermark (FPS + название)
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath(MOD_ID, "watermark"),
                (graphics, deltaTracker) -> {
                    if (watermarkHUD.isEnabled()) {
                        watermarkHUD.render(graphics, deltaTracker);
                    }
                }
        );

        // 5. Рендер мира: JumpCircles (совместимо с Sodium — только лёгкие частицы)
        WorldRenderEvents.AFTER_ENTITIES.register(context -> {
            if (jumpCircles.isEnabled()) {
                jumpCircles.renderWorld(context);
            }
        });
    }

    public static KeyMapping getOpenGuiKey() {
        return openGuiKey;
    }
}
