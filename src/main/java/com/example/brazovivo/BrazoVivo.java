package com.example.brazovivo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.*;

public class BrazoVivo implements ClientModInitializer {
    /** Duración del gesto en milisegundos. */
    private static final float DURACION = 
    800f;
    private static long inicio = -1;

    @Override
    public void onInitializeClient() {
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (level.isClientSide() && player == Minecraft.getInstance().player && !player.isSpectator()
                    && !(player.isSecondaryUseActive() && !player.getItemInHand(hand).isEmpty())
                    && esInteractivo(level.getBlockState(hit.getBlockPos()).getBlock())) {
                inicio = System.nanoTime();
            }
            return InteractionResult.PASS;
        });
    }

    private static boolean esInteractivo(Block b) {
        return b instanceof DoorBlock || b instanceof TrapDoorBlock || b instanceof FenceGateBlock
                || b instanceof LeverBlock || b instanceof ButtonBlock || b instanceof ChestBlock
                || b instanceof EnderChestBlock || b instanceof BarrelBlock || b instanceof ShulkerBoxBlock;
    }

    /** 0 = brazo normal, 1 = brazo totalmente estirado. */
    public static float fuerza() {
        if (inicio < 0) return 0f;
        float t = (System.nanoTime() - inicio) / 1_000_000f / DURACION;
        if (t >= 1f) {
            inicio = -1;
            return 0f;
        }
        
        return Math.min(1f, (float) Math.sin(Math.PI * t) * 1.6f);
    }
}
