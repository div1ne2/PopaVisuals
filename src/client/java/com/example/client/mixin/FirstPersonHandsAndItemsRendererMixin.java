package com.example.client.mixin;

import com.example.client.ModuleManager;
import com.example.client.ViewModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsAndItemsRendererMixin {

    @Inject(method = "submitHandsWithItems", at = @At("HEAD"))
    private void onRenderHands(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, CallbackInfo ci) {
        ViewModel vm = (ViewModel) ModuleManager.MODULES.stream()
                .filter(m -> m instanceof ViewModel)
                .findFirst()
                .orElse(null);

        if (vm == null || !vm.isEnabled()) {
            return;
        }

        poseStack.pushPose();
        poseStack.translate(vm.offsetX, vm.offsetY, vm.offsetZ);

        if (vm.rotX != 0.0f) poseStack.mulPose(Axis.XP.rotationDegrees(vm.rotX));
        if (vm.rotY != 0.0f) poseStack.mulPose(Axis.YP.rotationDegrees(vm.rotY));
        if (vm.rotZ != 0.0f) poseStack.mulPose(Axis.ZP.rotationDegrees(vm.rotZ));

        poseStack.scale(vm.scale, vm.scale, vm.scale);
    }

    @Inject(method = "submitHandsWithItems", at = @At("RETURN"))
    private void onRenderHandsReturn(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, CallbackInfo ci) {
        ViewModel vm = (ViewModel) ModuleManager.MODULES.stream()
                .filter(m -> m instanceof ViewModel)
                .findFirst()
                .orElse(null);

        if (vm != null && vm.isEnabled()) {
            poseStack.popPose();
        }
    }
}
