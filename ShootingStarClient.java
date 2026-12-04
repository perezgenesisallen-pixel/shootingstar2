package com.example.shootingstar;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class ShootingStarClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ShootingStarMod.SHOOTING_STAR, ShootingStarRenderer::new);
    }
}
