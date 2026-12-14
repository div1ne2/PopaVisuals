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
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsAndItemsRendererMixin {

    @Inject(
        method = "submitArmWithItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;applyItemArmTransform(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/entity/HumanoidArm;F)V",
            ordinal = 0,
            shift = At.Shift.AFTER
        )
    )
    private void onAfterArmTransform(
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
        applyViewModelTransform(poseStack);
    }

    @Inject(method = "renderPlayerArm", at = @At("HEAD"))
    private void onRenderPlayerArm(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            float inverseArmHeight,
            float attackValue,
            HumanoidArm arm,
            PlayerRenderState playerState,
            CallbackInfo ci
    ) {
        applyViewModelTransform(poseStack);
    }

    private void applyViewModelTransform(PoseStack poseStack) {
        ViewModel vm = (ViewModel) ModuleManager.MODULES.stream()
                .filter(m -> m instanceof ViewModel)
                .findFirst()
                .orElse(null);

        if (vm == null || !vm.isEnabled()) {
            return;
        }

        poseStack.translate(vm.offsetX, vm.offsetY, vm.offsetZ);

        if (vm.rotX != 0.0f) poseStack.rotateDegrees(Axis.XP, vm.rotX);
        if (vm.rotY != 0.0f) poseStack.rotateDegrees(Axis.YP, vm.rotY);
        if (vm.rotZ != 0.0f) poseStack.rotateDegrees(Axis.ZP, vm.rotZ);

        poseStack.scale(vm.scale, vm.scale, vm.scale);
    }
}
