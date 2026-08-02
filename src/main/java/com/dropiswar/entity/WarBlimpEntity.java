package com.dropiswar.entity;

import com.dropiswar.item.WarItems;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.EnumSet;
import java.util.List;

/**
 * A flying bomber. Point your camera and fly; anything hostile passing underneath gets a
 * lit block of TNT dropped on it.
 */
public class WarBlimpEntity extends WarVehicleEntity {
	public WarBlimpEntity(EntityType<? extends WarBlimpEntity> type, World world) {
		super(type, world);
		this.setNoGravity(true);
	}

	private static final List<HullPart> HULL = List.of(
			// Envelope
			new HullPart(Blocks.LIGHT_GRAY_CONCRETE.getDefaultState(), 0.0F, 1.2F, 0.0F, 2.6F, 1.9F, 4.4F),
			new HullPart(Blocks.RED_CONCRETE.getDefaultState(), 0.0F, 1.5F, -2.35F, 1.6F, 1.3F, 0.5F),
			// Gondola
			new HullPart(Blocks.SPRUCE_PLANKS.getDefaultState(), 0.0F, 0.0F, 0.3F, 1.1F, 0.75F, 1.9F)
	);

	public static DefaultAttributeContainer.Builder createBlimpAttributes() {
		return MobEntity.createMobAttributes()
				.add(EntityAttributes.MAX_HEALTH, 60.0D)
				.add(EntityAttributes.MOVEMENT_SPEED, 0.3D)
				.add(EntityAttributes.KNOCKBACK_RESISTANCE, 1.0D)
				.add(EntityAttributes.FOLLOW_RANGE, 48.0D);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new BombingGoal());
	}

	/** Old FlyingEntity-style travel: no gravity, camera-relative thrust, gentle drag. */
	@Override
	public void travel(Vec3d movementInput) {
		if (this.isLogicalSideForUpdatingMovement()) {
			this.updateVelocity(0.05F, movementInput);
			this.move(MovementType.SELF, this.getVelocity());
			this.setVelocity(this.getVelocity().multiply(0.88D));
		}
	}

	@Override
	protected Vec3d getControlledMovementInput(PlayerEntity controllingPlayer, Vec3d movementInput) {
		float forward = controllingPlayer.forwardSpeed;
		// Climb and dive with the camera pitch.
		double vertical = forward != 0.0F
				? -Math.sin(Math.toRadians(controllingPlayer.getPitch())) * Math.abs(forward)
				: 0.0D;
		return new Vec3d(controllingPlayer.sidewaysSpeed * 0.4F, vertical, forward);
	}

	@Override
	protected List<HullPart> hull() {
		return HULL;
	}

	@Override
	protected Vec3d seatOffset() {
		return new Vec3d(0.0D, 0.55D, 0.3D);
	}

	@Override
	protected Item wreckage() {
		return WarItems.WAR_BLIMP;
	}

	/** Scans for hostiles below and rolls a lit TNT block out of the gondola. */
	private class BombingGoal extends Goal {
		private int fuse;

		BombingGoal() {
			this.setControls(EnumSet.noneOf(Control.class));
		}

		@Override
		public boolean canStart() {
			return WarBlimpEntity.this.isAlive();
		}

		@Override
		public void tick() {
			if (--fuse > 0 || !(WarBlimpEntity.this.getEntityWorld() instanceof ServerWorld world)) {
				return;
			}

			Box killbox = WarBlimpEntity.this.getBoundingBox().stretch(0.0D, -30.0D, 0.0D).expand(6.0D, 0.0D, 6.0D);
			List<HostileEntity> targets = world.getEntitiesByClass(HostileEntity.class, killbox,
					target -> target.isAlive() && target.getY() < WarBlimpEntity.this.getY());
			if (targets.isEmpty()) {
				return;
			}

			HostileEntity target = targets.get(world.getRandom().nextInt(targets.size()));
			TntEntity bomb = new TntEntity(world,
					target.getX(), WarBlimpEntity.this.getY() - 0.6D, target.getZ(),
					WarBlimpEntity.this.getControllingPassenger());
			world.spawnEntity(bomb);
			world.playSound(null, WarBlimpEntity.this.getBlockPos(), SoundEvents.ENTITY_TNT_PRIMED,
					SoundCategory.NEUTRAL, 1.5F, 0.8F);

			fuse = 50;
		}
	}
}
