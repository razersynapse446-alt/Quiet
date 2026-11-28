package com.fpsboost.client;

import com.fpsboost.config.FPSBoostConfig;
import com.fpsboost.util.RenderOptimizations;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FPSBoostClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("FPSBoostClient");

    @Override
    public void onInitializeClient() {
        FPSBoostConfig.load();
        RenderOptimizations.initialize();

        // Register render event hooks for frustum culling
        WorldRenderEvents.BEFORE_ENTITIES.register(context -> {
            if (FPSBoostConfig.enableFrustumCulling) {
                RenderOptimizations.applyFrustumCulling(context.camera().getPosition());
            }
        });

        // Periodic chunk cache cleanup
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.level != null && FPSBoostConfig.enableChunkCache) {
                RenderOptimizations.cleanupChunkCache(client.level);
            }
        });

        LOGGER.info("FPSBoost client initialized with optimizations: " +
            "frustumCulling=" + FPSBoostConfig.enableFrustumCulling +
            ", chunkCache=" + FPSBoostConfig.enableChunkCache +
            ", particleLimit=" + FPSBoostConfig.maxParticles);
    }
}