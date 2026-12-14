package com.example.client.mixin;

import com.example.client.ModuleManager;
import com.example.client.ViewModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsAndItemsRendererMixin {

    @Unique
    private boolean popavisuals$pushed = false;

    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void onArmStart(
            PlayerRenderState playerState,
            FirstPersonHandsAndItemsRenderState state,
            float partialTicks,
            float xRot,
            InteractionHand hand,
            float attack,
            ItemStack itemStack,
            float inverseArmHeight,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            CallbackInfo ci
    ) {
        this.popavisuals$pushed = false;

        ViewModel vm = (ViewModel) ModuleManager.MODULES.stream()
                .filter(m -> m instanceof ViewModel)
                .findFirst()
                .orElse(null);

        if (vm == null || !vm.isEnabled()) {
            return;
        }

        boolean isMainHand = hand == InteractionHand.MAIN_HAND;

        float ox = isMainHand ? vm.mainX : vm.offX;
        float oy = isMainHand ? vm.mainY : vm.offY;
        float oz = isMainHand ? vm.mainZ : vm.offZ;
        float sc = isMainHand ? vm.mainScale : vm.offScale;
        float rx = isMainHand ? vm.mainRotX : vm.offRotX;
        float ry = isMainHand ? vm.mainRotY : vm.offRotY;
        float rz = isMainHand ? vm.mainRotZ : vm.offRotZ;

        poseStack.pushPose();
        this.popavisuals$pushed = true;

        poseStack.translate(ox, oy, oz);

        if (rx != 0.0f) poseStack.rotateDegrees(Axis.XP, rx);
        if (ry != 0.0f) poseStack.rotateDegrees(Axis.YP, ry);
        if (rz != 0.0f) poseStack.rotateDegrees(Axis.ZP, rz);

        // Применяем независимый масштаб для правой/левой руки
        poseStack.scale(sc, sc, sc);
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"))
    private void onArmReturn(
            PlayerRenderState playerState,
            FirstPersonHandsAndItemsRenderState state,
            float partialTicks,
            float xRot,
            InteractionHand hand,
            float attack,
            ItemStack itemStack,
            float inverseArmHeight,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            CallbackInfo ci
    ) {
        if (this.popavisuals$pushed) {
            poseStack.popPose();
            this.popavisuals$pushed = false;
        }
    }
}
