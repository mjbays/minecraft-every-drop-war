package com.dropiswar.client;

import com.dropiswar.entity.WarEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.render.entity.EmptyEntityRenderer;

/**
 * Vehicles render through their block-display hulls, so the entities themselves draw nothing —
 * but the client still requires a renderer registered for every entity type.
 */
public class EveryDropIsWarClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(WarEntities.BATTLE_TANK, EmptyEntityRenderer::new);
		EntityRendererRegistry.register(WarEntities.WAR_BLIMP, EmptyEntityRenderer::new);
	}
}
