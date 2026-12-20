package com.mascota;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.TamableAnimal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class MascotaEntity extends TamableAnimal {
	private static final EntityDataAccessor<Boolean> TRANSFORMED =
			SynchedEntityData.defineId(MascotaEntity.class, EntityDataSerializers.BOOLEAN);

	private static final Identifier MOD_ESCALA = Identifier.fromNamespaceAndPath(MascotaMod.MOD_ID, "forma_fuerte_escala");
	private static final Identifier MOD_DANO = Identifier.fromNamespaceAndPath(MascotaMod.MOD_ID, "forma_fuerte_dano");

	private static final int DURACION_FORMA = 400; // 20 segundos
	private static final int ESPERA_FORMA = 600;   // 30 segundos antes de poder transformarse otra vez

	private int ticksForma = 0;
	private int ticksEspera = 0;

	public MascotaEntity(EntityType<? extends MascotaEntity> type, Level level) {
		super(type, level);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 24.0)
				.add(Attributes.MOVEMENT_SPEED, 0.32)
				.add(Attributes.ATTACK_DAMAGE, 4.0)
				.add(Attributes.FOLLOW_RANGE, 24.0);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(TRANSFORMED, false);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(1, new FloatGoal(this));
		this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
		this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2, true));
		this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.1, 8.0f, 2.0f));
		this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0f));
		this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
		this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
		// Ataca mobs hostiles cercanos (menos creepers, para que no explote) solo si ya es tuya
		this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
				(target, level) -> this.isTame() && !(target instanceof Creeper)));
	}

	public boolean isTransformed() {
		return this.entityData.get(TRANSFORMED);
	}

	private void transformar() {
		this.entityData.set(TRANSFORMED, true);
		this.ticksForma = DURACION_FORMA;

		AttributeInstance escala = this.getAttribute(Attributes.SCALE);
		if (escala != null) {
			escala.addOrUpdateTransientModifier(new AttributeModifier(MOD_ESCALA, 0.7, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
		}
		AttributeInstance dano = this.getAttribute(Attributes.ATTACK_DAMAGE);
		if (dano != null) {
			dano.addOrUpdateTransientModifier(new AttributeModifier(MOD_DANO, 5.0, AttributeModifier.Operation.ADD_VALUE));
		}
		this.heal(8.0f);
		this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.WITHER_SPAWN, SoundSource.NEUTRAL, 0.6f, 1.6f);
		if (this.level() instanceof ServerLevel server) {
			server.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.5, this.getZ(), 25, 0.4, 0.4, 0.4, 0.05);
		}
	}

	private void volverANormal() {
		this.entityData.set(TRANSFORMED, false);
		this.ticksEspera = ESPERA_FORMA;
		AttributeInstance escala = this.getAttribute(Attributes.SCALE);
		if (escala != null) {
			escala.removeModifier(MOD_ESCALA);
		}
		AttributeInstance dano = this.getAttribute(Attributes.ATTACK_DAMAGE);
		if (dano != null) {
			dano.removeModifier(MOD_DANO);
		}
		if (this.level() instanceof ServerLevel server) {
			server.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.5, this.getZ(), 15, 0.3, 0.3, 0.3, 0.03);
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			return;
		}
		if (this.isTransformed()) {
			this.ticksForma--;
			if (this.ticksForma <= 0) {
				this.volverANormal();
			}
		} else {
			if (this.ticksEspera > 0) {
				this.ticksEspera--;
			}
			// Se transforma cuando esta peleando y le queda la mitad de vida o menos
			boolean peleando = this.getTarget() != null;
			boolean herida = this.getHealth() <= this.getMaxHealth() * 0.5f;
			if (this.isTame() && peleando && herida && this.ticksEspera == 0) {
				this.transformar();
			}
		}
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		if (!this.isTame() && stack.is(Items.APPLE)) {
			if (!this.level().isClientSide()) {
				stack.consume(1, player);
				this.tame(player);
				this.level().broadcastEntityEvent(this, (byte) 7);
			}
			return InteractionResult.SUCCESS;
		}

		if (this.isTame() && this.isOwnedBy(player) && hand == InteractionHand.MAIN_HAND && stack.isEmpty()) {
			if (!this.level().isClientSide()) {
				boolean sentar = !this.isOrderedToSit();
				this.setOrderedToSit(sentar);
				this.setInSittingPose(sentar);
				this.getNavigation().stop();
				this.setTarget(null);
			}
			return InteractionResult.SUCCESS;
		}

		return super.mobInteract(player, hand);
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(Items.APPLE);
	}

	@Override
	public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
		return null;
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.CAT_AMBIENT;
	}
}
