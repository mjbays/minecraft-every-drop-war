package com.dropiswar.entity;

import com.dropiswar.item.WarItems;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RangedAttackMob;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.ProjectileAttackGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.FireballEntity;
import net.minecraft.item.Item;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.List;

/**
 * A drivable tank with an automatic turret. Drive it wherever; the cannon picks its own
 * targets and shells any hostile mob in range, ridden or parked.
 */
public class BattleTankEntity extends WarVehicleEntity implements RangedAttackMob {
	private static final List<HullPart> HULL = List.of(
			// Tracks
			new HullPart(Blocks.COAL_BLOCK.getDefaultState(), -1.1F, 0.0F, 0.0F, 0.55F, 0.7F, 2.9F),
			new HullPart(Blocks.COAL_BLOCK.getDefaultState(), 1.1F, 0.0F, 0.0F, 0.55F, 0.7F, 2.9F),
			// Hull
			new HullPart(Blocks.GRAY_CONCRETE.getDefaultState(), 0.0F, 0.35F, 0.0F, 1.9F, 0.65F, 3.1F),
			// Turret
			new HullPart(Blocks.CYAN_TERRACOTTA.getDefaultState(), 0.0F, 1.0F, -0.2F, 1.2F, 0.55F, 1.4F),
			// Barrel
			new HullPart(Blocks.GRAY_CONCRETE.getDefaultState(), 0.0F, 1.15F, 1.5F, 0.25F, 0.25F, 1.8F)
	);

	public BattleTankEntity(EntityType<? extends BattleTankEntity> type, World world) {
		super(type, world);
	}

	public static DefaultAttributeContainer.Builder createTankAttributes() {
		return MobEntity.createMobAttributes()
				.add(EntityAttributes.MAX_HEALTH, 100.0D)
				.add(EntityAttributes.MOVEMENT_SPEED, 0.32D)
				.add(EntityAttributes.ARMOR, 16.0D)
				.add(EntityAttributes.KNOCKBACK_RESISTANCE, 1.0D)
				.add(EntityAttributes.STEP_HEIGHT, 1.1D)
				.add(EntityAttributes.FOLLOW_RANGE, 32.0D);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new ProjectileAttackGoal(this, 0.0D, 50, 24.0F));
		this.targetSelector.add(1, new ActiveTargetGoal<>(this, HostileEntity.class, true));
	}

	@Override
	public void shootAt(LivingEntity target, float pullProgress) {
		Vec3d muzzle = this.getEntityPos().add(0.0D, 1.3D, 0.0D);
		fireCannon(new Vec3d(
				target.getX() - muzzle.x,
				target.getBodyY(0.5D) - muzzle.y,
				target.getZ() - muzzle.z));
	}

	/** Fires the main gun along the given direction. Used by the turret AI and the driver. */
	public void fireCannon(Vec3d direction) {
		if (!(this.getEntityWorld() instanceof ServerWorld world)) {
			return;
		}

		Vec3d aim = direction.normalize();
		Vec3d muzzle = this.getEntityPos().add(0.0D, 1.3D, 0.0D);

		FireballEntity shell = new FireballEntity(world, this, aim, 1);
		shell.setPosition(muzzle.add(aim.multiply(1.6D)));
		world.spawnEntity(shell);

		world.playSound(null, this.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
				SoundCategory.NEUTRAL, 2.0F, 1.4F);
	}

	@Override
	protected net.minecraft.text.Text mountHint() {
		return net.minecraft.text.Text.translatable("dropiswar.tank.hint");
	}

	@Override
	protected List<HullPart> hull() {
		return HULL;
	}

	@Override
	protected Vec3d seatOffset() {
		return new Vec3d(0.0D, 1.6D, -0.9D);
	}

	@Override
	protected Item wreckage() {
		return WarItems.BATTLE_TANK;
	}
}
