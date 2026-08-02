package com.dropiswar.war;

import com.dropiswar.item.WarEffect;
import com.dropiswar.item.WarWeaponItem;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.EntityTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/**
 * Applies the signature effect of a {@link WarWeaponItem} after a hit lands.
 * <p>
 * Hooked into the generic damage event rather than the item class so that a zombie swinging a
 * looted Blaze Lance sets you on fire just as surely as you would set it on fire.
 */
public final class WarWeaponEffects {
	private WarWeaponEffects() {
	}

	/**
	 * Some effects deal damage themselves, which fires this same event again with the attacker still
	 * holding the same weapon. Without this guard a Siege Maul shockwave recurses until the stack
	 * gives out.
	 */
	private static final ThreadLocal<Boolean> APPLYING = ThreadLocal.withInitial(() -> Boolean.FALSE);

	public static void register() {
		ServerLivingEntityEvents.AFTER_DAMAGE.register(WarWeaponEffects::onDamage);
	}

	private static void onDamage(LivingEntity target, DamageSource source, float baseDamage, float damage, boolean blocked) {
		if (blocked || damage <= 0.0F || APPLYING.get()) {
			return;
		}
		if (!(source.getAttacker() instanceof LivingEntity attacker) || attacker == target) {
			return;
		}
		if (!(target.getEntityWorld() instanceof ServerWorld world)) {
			return;
		}

		ItemStack weapon = attacker.getMainHandStack();
		if (!(weapon.getItem() instanceof WarWeaponItem warWeapon)) {
			return;
		}

		APPLYING.set(Boolean.TRUE);
		try {
			apply(world, warWeapon.getEffect(), attacker, target, damage);
		} finally {
			APPLYING.set(Boolean.FALSE);
		}
	}

	private static void apply(ServerWorld world, WarEffect effect, LivingEntity attacker, LivingEntity target, float damage) {
		switch (effect) {
			case BLEED -> {
				if (world.random.nextFloat() < 0.3F) {
					target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 60, 0));
					particles(world, target, ParticleTypes.DAMAGE_INDICATOR, 6);
				}
			}
			case BONE_BREAK -> {
				target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 60, 1));
				if (isUndead(target)) {
					target.damage(world, attacker.getDamageSources().magic(), 4.0F);
					particles(world, target, ParticleTypes.SOUL, 8);
				}
			}
			case VENOM -> target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 80, 0));
			case DETONATE -> {
				if (world.random.nextFloat() < 0.15F) {
					world.createExplosion(attacker, target.getX(), target.getBodyY(0.5D), target.getZ(),
							2.5F, World.ExplosionSourceType.NONE);
				}
			}
			case BLINK -> {
				if (world.random.nextFloat() < 0.25F) {
					Vec3d behind = target.getEntityPos().subtract(target.getRotationVec(1.0F).multiply(1.5D));
					attacker.requestTeleport(behind.x, target.getY(), behind.z);
					world.playSound(null, attacker.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT,
							SoundCategory.PLAYERS, 0.8F, 1.0F);
					particles(world, attacker, ParticleTypes.PORTAL, 16);
				}
			}
			case IMMOLATE -> {
				target.setOnFireFor(6.0F);
				if (!target.isFireImmune()) {
					target.damage(world, attacker.getDamageSources().inFire(), 2.0F);
				}
				particles(world, target, ParticleTypes.FLAME, 10);
			}
			case SHOCKWAVE -> {
				Box area = target.getBoundingBox().expand(3.5D);
				List<LivingEntity> nearby = world.getEntitiesByClass(LivingEntity.class, area,
						other -> other != attacker && other != target && other.isAlive());
				for (LivingEntity other : nearby) {
					other.damage(world, attacker.getDamageSources().mobAttack(attacker), damage * 0.4F);
					knockAway(other, target);
				}
				knockAway(target, attacker);
				particles(world, target, ParticleTypes.EXPLOSION, 3);
				world.playSound(null, target.getBlockPos(), SoundEvents.ITEM_MACE_SMASH_GROUND,
						SoundCategory.PLAYERS, 1.0F, 0.8F);
			}
			case LIFESTEAL -> {
				attacker.heal(Math.min(damage * 0.35F, 6.0F));
				target.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 60, 0));
				particles(world, attacker, ParticleTypes.SCULK_SOUL, 8);
			}
		}
	}

	private static boolean isUndead(LivingEntity entity) {
		return entity.getType().isIn(EntityTypeTags.UNDEAD);
	}

	private static void knockAway(LivingEntity victim, Entity origin) {
		Vec3d push = victim.getEntityPos().subtract(origin.getEntityPos()).normalize().multiply(1.1D).add(0.0D, 0.45D, 0.0D);
		victim.addVelocity(push.x, push.y, push.z);
		victim.velocityDirty = true;
	}

	private static void particles(ServerWorld world, Entity at, net.minecraft.particle.ParticleEffect particle, int count) {
		world.spawnParticles(particle, at.getX(), at.getBodyY(0.6D), at.getZ(), count, 0.3D, 0.3D, 0.3D, 0.05D);
	}
}
