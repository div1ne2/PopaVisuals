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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class FirstPersonHandsAndItemsRendererMixin {

    @Unique
    private boolean popavisuals$transformed = false;

    @Unique
    private boolean popavisuals$pushed = false;

    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void onArmStart(CallbackInfo ci) {
        this.popavisuals$transformed = false;
        this.popavisuals$pushed = false;
    }

    // Пустая рука (Main / Off Hand)
    @Inject(
        method = "submitArmWithItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/FirstPersonHandsAndItemsRenderer;renderPlayerArm(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IFFLnet/minecraft/world/entity/HumanoidArm;Lnet/minecraft/client/renderer/state/level/PlayerRenderState;)V",
            shift = At.Shift.BEFORE
        )
    )
    private void onRenderEmptyArm(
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
        applyViewModelTransform(poseStack, hand == InteractionHand.MAIN_HAND);
    }

    // Предмет в руке (Main / Off Hand)
    @Inject(
        method = "submitArmWithItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/item/ItemStackRenderState;submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;III)V",
            shift = At.Shift.BEFORE
        )
    )
    private void onRenderHeldItem(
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
        applyViewModelTransform(poseStack, hand == InteractionHand.MAIN_HAND);
    }

    // Резервный инжект для пустой руки напрямую в renderPlayerArm по HumanoidArm.RIGHT / LEFT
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
        applyViewModelTransform(poseStack, arm == HumanoidArm.RIGHT);
    }

    @Inject(method = "submitArmWithItem", at = @At("RETURN"))
    private void onArmReturn(CallbackInfo ci, PoseStack poseStack) {
        if (this.popavisuals$pushed) {
            poseStack.popPose();
            this.popavisuals$pushed = false;
            this.popavisuals$transformed = false;
        }
    }

    @Unique
    private void applyViewModelTransform(PoseStack poseStack, boolean isMainHand) {
        if (this.popavisuals$transformed) {
            return;
        }

        ViewModel vm = (ViewModel) ModuleManager.MODULES.stream()
                .filter(m -> m instanceof ViewModel)
                .findFirst()
                .orElse(null);

        if (vm == null || !vm.isEnabled()) {
            return;
        }

        this.popavisuals$transformed = true;

        float ox, oy, oz, sc, rx, ry, rz;
        if (isMainHand) {
            ox = vm.mainX;
            oy = vm.mainY;
            oz = vm.mainZ;
            sc = vm.mainScale;
            rx = vm.mainRotX;
            ry = vm.mainRotY;
            rz = vm.mainRotZ;
        } else {
            ox = vm.offX;
            oy = vm.offY;
            oz = vm.offZ;
            sc = vm.offScale;
            rx = vm.offRotX;
            ry = vm.offRotY;
            rz = vm.offRotZ;
        }

        poseStack.pushPose();
        this.popavisuals$pushed = true;

        poseStack.translate(ox, oy, oz);

        if (rx != 0.0f) poseStack.rotateDegrees(Axis.XP, rx);
        if (ry != 0.0f) poseStack.rotateDegrees(Axis.YP, ry);
        if (rz != 0.0f) poseStack.rotateDegrees(Axis.ZP, rz);

        poseStack.scale(sc, sc, sc);
    }
}
