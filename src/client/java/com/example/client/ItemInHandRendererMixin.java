package com.example.mixin.client;

import com.example.client.ModuleManager;
import com.example.client.ViewModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

    @Inject(method = "renderHandsWithItems", at = @At("HEAD"))
    private void onRenderHands(float partialTick, PoseStack poseStack, SubmitNodeCollector nodeCollector, LocalPlayer player, int packedLight, CallbackInfo ci) {
        ViewModel vm = (ViewModel) ModuleManager.MODULES.stream()
                .filter(m -> m instanceof ViewModel)
                .findFirst()
                .orElse(null);

        if (vm == null || !vm.isEnabled()) {
            return;
        }

        // Применяем трансформации
        poseStack.pushPose();

        // Смещение
        poseStack.translate(vm.offsetX, vm.offsetY, vm.offsetZ);

        // Повороты (26.3: rotateDegrees вместо mulPose)
        if (vm.rotX != 0.0f) poseStack.rotateDegrees(Axis.XP, vm.rotX);
        if (vm.rotY != 0.0f) poseStack.rotateDegrees(Axis.YP, vm.rotY);
        if (vm.rotZ != 0.0f) poseStack.rotateDegrees(Axis.ZP, vm.rotZ);

        // Масштаб
        poseStack.scale(vm.scale, vm.scale, vm.scale);
    }

    @Inject(method = "renderHandsWithItems", at = @At("RETURN"))
    private void onRenderHandsReturn(float partialTick, PoseStack poseStack, SubmitNodeCollector nodeCollector, LocalPlayer player, int packedLight, CallbackInfo ci) {
        ViewModel vm = (ViewModel) ModuleManager.MODULES.stream()
                .filter(m -> m instanceof ViewModel)
                .findFirst()
                .orElse(null);

        if (vm != null && vm.isEnabled()) {
            poseStack.popPose();
        }
    }
}
