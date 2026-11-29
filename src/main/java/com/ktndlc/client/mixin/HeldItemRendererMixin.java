package com.ktndlc.client.mixin;

import com.ktndlc.client.KTndlcClient;
import com.ktndlc.client.module.impl.ViewModelModule;
import com.ktndlc.client.module.impl.SwordVisualsModule;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void ktndlc$beginViewModel(AbstractClientPlayerEntity player,
                                        float tickProgress,
                                        float pitch,
                                        Hand hand,
                                        float swingProgress,
                                        ItemStack item,
                                        float equipProgress,
                                        MatrixStack matrices,
                                        VertexConsumerProvider vertexConsumers,
                                        int light,
                                        CallbackInfo ci) {
        if (KTndlcClient.MODULES == null) return;
        boolean viewModel = KTndlcClient.MODULES.enabled("ViewModel");
        boolean swordVisuals = KTndlcClient.MODULES.enabled("SwordVisuals") && SwordVisualsModule.applies(item, hand);
        if (viewModel) {
            matrices.push();
            float handDirection = hand == Hand.OFF_HAND ? -1.0f : 1.0f;
            matrices.translate(ViewModelModule.x * handDirection, ViewModelModule.y, ViewModelModule.z);
            matrices.scale(ViewModelModule.scale, ViewModelModule.scale, ViewModelModule.scale);
        }
        if (swordVisuals) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(SwordVisualsModule.rotationX));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(SwordVisualsModule.rotationY));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(SwordVisualsModule.rotationZ));
            matrices.scale(SwordVisualsModule.scale, SwordVisualsModule.scale, SwordVisualsModule.scale);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void ktndlc$endViewModel(AbstractClientPlayerEntity player,
                                      float tickProgress,
                                      float pitch,
                                      Hand hand,
                                      float swingProgress,
                                      ItemStack item,
                                      float equipProgress,
                                      MatrixStack matrices,
                                      VertexConsumerProvider vertexConsumers,
                                      int light,
                                      CallbackInfo ci) {
        if (KTndlcClient.MODULES == null) return;
        boolean swordVisuals = KTndlcClient.MODULES.enabled("SwordVisuals") && SwordVisualsModule.applies(item, hand);
        boolean viewModel = KTndlcClient.MODULES.enabled("ViewModel");
        if (swordVisuals) matrices.pop();
        if (viewModel) matrices.pop();
    }
}
