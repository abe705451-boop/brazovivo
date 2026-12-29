package com.example.brazovivo.mixin;

import com.example.brazovivo.BrazoVivo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Primera persona: empuja la mano principal hacia adelante. */
@Mixin(targets = "net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer")
public abstract class PrimeraPersonaMixin {
    @Unique private boolean brazovivo$principal;
    @Unique private PoseStack brazovivo$pila;

    @ModifyVariable(method = "submitArmWithItem", at = @At("HEAD"), argsOnly = true)
    private InteractionHand brazovivo$mano(InteractionHand mano) {
        brazovivo$principal = mano == InteractionHand.MAIN_HAND;
        return mano;
    }

    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void brazovivo$limpiar(CallbackInfo ci) {
        brazovivo$pila = null;
    }

    @ModifyVariable(method = "submitArmWithItem", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/PoseStack;pushPose()V", shift = At.Shift.AFTER), argsOnly = true)
    private PoseStack brazovivo$mover(PoseStack pila) {
        var jugador = Minecraft.getInstance().player;
        float f = BrazoVivo.fuerza();
        if (jugador != null && brazovivo$principal && f > 0f && brazovivo$pila == null) {
            float lado = jugador.getMainArm() == HumanoidArm.RIGHT ? 1f : -1f;
            pila.translate(-0.25f * lado * f, 0.18f * f, -0.45f * f);
            brazovivo$pila = pila;
        }
        return pila;
    }
}
