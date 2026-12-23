package com.handview.mixin;

import com.handview.Config;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    private static Config.HandSettings handview$get(Hand hand) {
        return hand == Hand.MAIN_HAND ? Config.INSTANCE.main : Config.INSTANCE.off;
    }

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void handview$before(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
            float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
            VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        Config.HandSettings s = handview$get(hand);
        if (s.hidden) {
            ci.cancel();
            return;
        }
        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == Arm.RIGHT ? 1f : -1f;
        // Rotate and scale around the hand itself, not the camera
        float px = side * 0.56f, py = -0.52f, pz = -0.72f;

        matrices.push();
        matrices.translate(px + s.x, py + s.y, pz + s.z);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(s.rotX));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(s.rotY));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(s.rotZ));
        matrices.scale(s.scale, s.scale, s.scale);
        matrices.translate(-px, -py, -pz);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void handview$after(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
            float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
            VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        matrices.pop();
    }

    // float args in order: tickDelta=0, pitch=1, swingProgress=2, equipProgress=3
    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private float handview$swing(float value, AbstractClientPlayerEntity player, float tickDelta, float pitch,
            Hand hand) {
        return handview$get(hand).noSwing ? 0f : value;
    }

    @ModifyVariable(method = "renderFirstPersonItem", at = @At("HEAD"), argsOnly = true, ordinal = 3)
    private float handview$equip(float value, AbstractClientPlayerEntity player, float tickDelta, float pitch,
            Hand hand) {
        return handview$get(hand).noEquip ? 0f : value;
    }
}
