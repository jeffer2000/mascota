package com.mascota.client;

import com.mascota.MascotaEntity;
import com.mascota.MascotaMod;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

public class MascotaRenderer extends MobRenderer<MascotaEntity, MascotaRenderState, MascotaModel> {
	private static final Identifier TEXTURA =
			Identifier.fromNamespaceAndPath(MascotaMod.MOD_ID, "textures/entity/mascota.png");
	private static final Identifier TEXTURA_FUERTE =
			Identifier.fromNamespaceAndPath(MascotaMod.MOD_ID, "textures/entity/mascota_fuerte.png");

	public MascotaRenderer(EntityRendererProvider.Context context) {
		super(context, new MascotaModel(context.bakeLayer(MascotaModel.LAYER)), 0.4f);
	}

	@Override
	public Identifier getTextureLocation(MascotaRenderState state) {
		return state.transformed ? TEXTURA_FUERTE : TEXTURA;
	}

	@Override
	public MascotaRenderState createRenderState() {
		return new MascotaRenderState();
	}

	@Override
	public void extractRenderState(MascotaEntity entity, MascotaRenderState state, float partialTick) {
		super.extractRenderState(entity, state, partialTick);
		state.transformed = entity.isTransformed();
	}
}
