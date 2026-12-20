package com.mascota.client;

import com.mascota.MascotaMod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class MascotaModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(MascotaModel.LAYER, MascotaModel::createLayer);
		EntityRendererRegistry.register(MascotaMod.MASCOTA, MascotaRenderer::new);
	}
}
