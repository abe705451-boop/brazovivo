package com.example.brazovivo.mixin;

import com.example.brazovivo.BrazoVivo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Tercera persona: apunta el brazo principal hacia donde mira el jugador. */
@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void brazovivo$estirar(HumanoidRenderState state, CallbackInfo ci) {
        var jugador = Minecraft.getInstance().player;
        if (jugador == null || !(state instanceof AvatarRenderState avatar) || avatar.id != jugador.getId()) return;
        float f = BrazoVivo.fuerza();
        if (f <= 0f) return;
        ModelPart brazo = jugador.getMainArm() == HumanoidArm.RIGHT ? rightArm : leftArm;
        brazo.xRot += ((head.xRot - (float) (Math.PI / 2)) - brazo.xRot) * f;
        brazo.yRot += (head.yRot - brazo.yRot) * f;
        brazo.zRot += (0f - brazo.zRot) * f;
    }
}
