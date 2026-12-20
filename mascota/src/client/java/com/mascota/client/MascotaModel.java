package com.mascota.client;

import com.mascota.MascotaMod;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

/**
 * Modelo provisional hecho con cubos. Cuando tengas tu modelo de Blockbench,
 * solo hay que reemplazar createLayer() y los nombres de las partes.
 */
public class MascotaModel extends EntityModel<MascotaRenderState> {
	public static final ModelLayerLocation LAYER =
			new ModelLayerLocation(Identifier.fromNamespaceAndPath(MascotaMod.MOD_ID, "mascota"), "main");

	private final ModelPart cabeza;
	private final ModelPart orejaIzq;
	private final ModelPart orejaDer;
	private final ModelPart rabo;
	private final ModelPart pataDelIzq;
	private final ModelPart pataDelDer;
	private final ModelPart pataTrasIzq;
	private final ModelPart pataTrasDer;

	public MascotaModel(ModelPart root) {
		super(root);
		this.cabeza = root.getChild("cabeza");
		this.orejaIzq = this.cabeza.getChild("oreja_izq");
		this.orejaDer = this.cabeza.getChild("oreja_der");
		this.rabo = root.getChild("rabo");
		this.pataDelIzq = root.getChild("pata_del_izq");
		this.pataDelDer = root.getChild("pata_del_der");
		this.pataTrasIzq = root.getChild("pata_tras_izq");
		this.pataTrasDer = root.getChild("pata_tras_der");
	}

	public static LayerDefinition createLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("cuerpo",
				CubeListBuilder.create().texOffs(0, 13).addBox(-3.0f, -4.0f, -4.0f, 6.0f, 5.0f, 8.0f),
				PartPose.offset(0.0f, 19.0f, 0.0f));

		PartDefinition cabeza = root.addOrReplaceChild("cabeza",
				CubeListBuilder.create().texOffs(0, 0).addBox(-3.0f, -4.0f, -5.0f, 6.0f, 5.0f, 5.0f),
				PartPose.offset(0.0f, 16.0f, -3.0f));

		cabeza.addOrReplaceChild("oreja_izq",
				CubeListBuilder.create().texOffs(30, 0).addBox(-1.0f, -3.0f, -0.5f, 2.0f, 3.0f, 1.0f),
				PartPose.offset(2.0f, -4.0f, -3.0f));
		cabeza.addOrReplaceChild("oreja_der",
				CubeListBuilder.create().texOffs(30, 0).mirror().addBox(-1.0f, -3.0f, -0.5f, 2.0f, 3.0f, 1.0f),
				PartPose.offset(-2.0f, -4.0f, -3.0f));

		root.addOrReplaceChild("rabo",
				CubeListBuilder.create().texOffs(30, 8).addBox(-1.0f, -1.0f, 0.0f, 2.0f, 2.0f, 4.0f),
				PartPose.offset(0.0f, 16.0f, 4.0f));

		CubeListBuilder pata = CubeListBuilder.create().texOffs(0, 32).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f);
		root.addOrReplaceChild("pata_del_izq", pata, PartPose.offset(2.0f, 20.0f, -3.0f));
		root.addOrReplaceChild("pata_del_der", pata, PartPose.offset(-2.0f, 20.0f, -3.0f));
		root.addOrReplaceChild("pata_tras_izq", pata, PartPose.offset(2.0f, 20.0f, 3.0f));
		root.addOrReplaceChild("pata_tras_der", pata, PartPose.offset(-2.0f, 20.0f, 3.0f));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(MascotaRenderState state) {
		super.setupAnim(state);

		float pos = state.walkAnimationPos;
		float vel = state.walkAnimationSpeed;
		float t = state.ageInTicks;

		// Patas: diagonales opuestas se mueven juntas
		this.pataDelIzq.xRot = (float) Math.cos(pos * 0.6662f) * 1.2f * vel;
		this.pataTrasDer.xRot = (float) Math.cos(pos * 0.6662f) * 1.2f * vel;
		this.pataDelDer.xRot = (float) Math.cos(pos * 0.6662f + Math.PI) * 1.2f * vel;
		this.pataTrasIzq.xRot = (float) Math.cos(pos * 0.6662f + Math.PI) * 1.2f * vel;

		// Cabeza mira hacia donde mira la entidad
		this.cabeza.yRot = state.yRot * ((float) Math.PI / 180.0f);
		this.cabeza.xRot = state.xRot * ((float) Math.PI / 180.0f);

		// Orejas: se mueven siempre un poco, mas rapido al caminar
		float aleteo = (float) Math.sin(t * 0.25f) * (0.08f + vel * 0.4f);
		this.orejaIzq.zRot = 0.2f + aleteo;
		this.orejaDer.zRot = -0.2f - aleteo;

		// Rabo: se menea de lado a lado
		this.rabo.yRot = (float) Math.sin(t * 0.2f) * (0.4f + vel * 0.5f);
		this.rabo.xRot = -0.5f;
	}
}
