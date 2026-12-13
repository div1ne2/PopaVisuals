package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public class ExampleModClient implements ClientModInitializer {

    public static final String MOD_ID = "popavisuals";
    public static final Minecraft MC = Minecraft.getInstance();

    private static KeyMapping openGuiKey;
    public static JumpCircles jumpCircles;
    public static WatermarkHUD watermarkHUD;

    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(MOD_ID, "main")
        );

        openGuiKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.popavisuals.open_gui",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_RSHIFT,
                category
        ));

        jumpCircles = new JumpCircles();
        watermarkHUD = new WatermarkHUD();
        jumpCircles.setEnabled(true);
        watermarkHUD.setEnabled(true);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGuiKey.consumeClick()) {
                // Minecraft.screen удалён в 26.3, используем client.gui.screen()
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new ClickGuiScreen());
                }
            }
            jumpCircles.onTick(client);
        });

        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                Identifier.fromNamespaceAndPath(MOD_ID, "watermark"),
                (graphics, deltaTracker) -> {
                    if (watermarkHUD.isEnabled()) {
                        watermarkHUD.render(graphics, deltaTracker);
                    }
                }
        );

        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(context -> {
            if (jumpCircles.isEnabled()) {
                jumpCircles.renderWorld(context);
            }
        });
    }
}
