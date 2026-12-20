package com.mascota;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class MascotaMod implements ModInitializer {
	public static final String MOD_ID = "mascotaverde";

	public static final ResourceKey<EntityType<?>> MASCOTA_KEY =
			ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MOD_ID, "mascota"));

	public static final EntityType<MascotaEntity> MASCOTA = FabricEntityType.Builder
			.createMob(MascotaEntity::new, MobCategory.CREATURE, builder -> builder.defaultAttributes(MascotaEntity::createAttributes))
			.sized(0.6f, 0.8f)
			.clientTrackingRange(10)
			.build(MASCOTA_KEY);

	@Override
	public void onInitialize() {
		Registry.register(BuiltInRegistries.ENTITY_TYPE, MASCOTA_KEY, MASCOTA);
	}
}
