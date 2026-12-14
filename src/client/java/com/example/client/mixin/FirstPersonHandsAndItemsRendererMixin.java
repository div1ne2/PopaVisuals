package com.example.client.mixin;

import com.example.client.ModuleManager;
import com.example.client.ViewModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsAndItemsRendererMixin {

    @Inject(method = "submitHandsWithItems", at = @At("HEAD"))
    private void onRenderHands(PoseStack poseStack, CallbackInfo ci) {
        ViewModel vm = (ViewModel) ModuleManager.MODULES.stream()
                .filter(m -> m instanceof ViewModel)
                .findFirst()
                .orElse(null);

        if (vm == null || !vm.isEnabled()) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(vm.offsetX, vm.offsetY, vm.offsetZ);

        // ✅ Правильный метод для 26.3: rotateDegrees(Axis, float)
        if (vm.rotX != 0.0f) poseStack.rotateDegrees(Axis.XP, vm.rotX);
        if (vm.rotY != 0.0f) poseStack.rotateDegrees(Axis.YP, vm.rotY);
        if (vm.rotZ != 0.0f) poseStack.rotateDegrees(Axis.ZP, vm.rotZ);

        poseStack.scale(vm.scale, vm.scale, vm.scale);
    }

    @Inject(method = "submitHandsWithItems", at = @At("RETURN"))
    private void onRenderHandsReturn(PoseStack poseStack, CallbackInfo ci) {
        ViewModel vm = (ViewModel) ModuleManager.MODULES.stream()
                .filter(m -> m instanceof ViewModel)
                .findFirst()
                .orElse(null);

        if (vm != null && vm.isEnabled()) {
            poseStack.popPose();
        }
    }
}
