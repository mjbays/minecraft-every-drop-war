package com.dropiswar.entity;

import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.decoration.DisplayEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AffineTransformation;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.joml.Matrix4f;

import java.util.List;

/**
 * A war machine the player can climb into and drive.
 * <p>
 * The hull is drawn with vanilla block-display entities riding the vehicle, so the whole thing
 * renders on unmodified vanilla rendering paths — the vehicle entity itself is invisible. Each
 * display carries a fixed translation/scale transform; the vehicle copies its yaw onto them every
 * tick so the hull turns with it.
 */
public abstract class WarVehicleEntity extends MobEntity {
	/** One block-display cuboid of the hull: which block, offset from the origin, and size. */
	public record HullPart(BlockState block, float x, float y, float z, float sx, float sy, float sz) {
	}

	protected WarVehicleEntity(EntityType<? extends WarVehicleEntity> type, World world) {
		super(type, world);
		this.setPersistent();
	}

	/** The cuboids this vehicle is built from. Offsets are relative to the entity origin, in blocks. */
	protected abstract List<HullPart> hull();

	/** Where the driver sits, relative to the origin. */
	protected abstract Vec3d seatOffset();

	/** The item this vehicle collapses back into when destroyed. */
	protected abstract Item wreckage();

	@Override
	public void tick() {
		super.tick();

		if (this.getEntityWorld() instanceof ServerWorld world && this.isAlive()
				&& !this.hasPassenger(e -> e instanceof DisplayEntity.BlockDisplayEntity)) {
			buildHull(world);
		}

		// Turn the hull with the vehicle.
		for (Entity passenger : this.getPassengerList()) {
			if (passenger instanceof DisplayEntity.BlockDisplayEntity display) {
				display.setYaw(this.getYaw());
			}
		}
	}

	private void buildHull(ServerWorld world) {
		for (HullPart part : hull()) {
			DisplayEntity.BlockDisplayEntity display =
					new DisplayEntity.BlockDisplayEntity(EntityType.BLOCK_DISPLAY, world);
			display.setPosition(this.getEntityPos());
			display.setBlockState(part.block());
			display.setTeleportDuration(2);
			// Center the cuboid on x/z: block models grow from the corner, so shift back by half.
			Matrix4f matrix = new Matrix4f()
					.translate(part.x() - part.sx() / 2.0F, part.y(), part.z() - part.sz() / 2.0F)
					.scale(part.sx(), part.sy(), part.sz());
			display.setTransformation(new AffineTransformation(matrix));

			world.spawnEntity(display);
			display.startRiding(this, true, false);
		}
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		if (passenger instanceof DisplayEntity.BlockDisplayEntity) {
			return true;
		}
		return !this.hasPassenger(e -> e instanceof PlayerEntity);
	}

	@Override
	public LivingEntity getControllingPassenger() {
		for (Entity passenger : this.getPassengerList()) {
			if (passenger instanceof PlayerEntity player) {
				return player;
			}
		}
		return null;
	}

	@Override
	protected void updatePassengerPosition(Entity passenger, PositionUpdater positionUpdater) {
		if (passenger instanceof DisplayEntity.BlockDisplayEntity) {
			positionUpdater.accept(passenger, this.getX(), this.getY(), this.getZ());
			return;
		}

		Vec3d seat = seatOffset().rotateY((float) Math.toRadians(-this.getYaw()));
		positionUpdater.accept(passenger, this.getX() + seat.x, this.getY() + seat.y, this.getZ() + seat.z);
	}

	@Override
	protected ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (player.shouldCancelInteraction() || this.hasPassenger(e -> e instanceof PlayerEntity)) {
			return ActionResult.PASS;
		}
		if (!this.getEntityWorld().isClient()) {
			player.startRiding(this);
			net.minecraft.text.Text hint = mountHint();
			if (hint != null) {
				player.sendMessage(hint, true);
			}
		}
		return ActionResult.SUCCESS;
	}

	/** Optional actionbar hint shown when a driver climbs in. */
	protected net.minecraft.text.Text mountHint() {
		return null;
	}

	@Override
	protected void tickControlled(PlayerEntity controllingPlayer, Vec3d movementInput) {
		super.tickControlled(controllingPlayer, movementInput);
		// Steer with the camera, tank-sim style.
		this.setRotation(controllingPlayer.getYaw(), 0.0F);
		this.bodyYaw = this.headYaw = this.getYaw();
	}

	@Override
	protected Vec3d getControlledMovementInput(PlayerEntity controllingPlayer, Vec3d movementInput) {
		float forward = controllingPlayer.forwardSpeed;
		if (forward < 0.0F) {
			forward *= 0.4F; // war machines reverse grudgingly
		}
		return new Vec3d(controllingPlayer.sidewaysSpeed * 0.3F, 0.0D, forward);
	}

	/**
	 * The default implementation reads the mob's internal {@code movementSpeed} field, which only
	 * AI move-control ever sets — and vehicles have no movement AI, so rider control gets speed 0.
	 * Horses and camels override this to read the attribute; so must we.
	 */
	@Override
	protected float getSaddledSpeed(PlayerEntity controllingPlayer) {
		return (float) this.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.MOVEMENT_SPEED);
	}

	@Override
	public void onDeath(DamageSource damageSource) {
		super.onDeath(damageSource);
		if (this.getEntityWorld() instanceof ServerWorld world) {
			this.dropStack(world, new ItemStack(wreckage()));
			discardHull();
		}
	}

	@Override
	public void remove(RemovalReason reason) {
		if (reason.shouldDestroy()) {
			discardHull();
		}
		super.remove(reason);
	}

	private void discardHull() {
		for (Entity passenger : List.copyOf(this.getPassengerList())) {
			if (passenger instanceof DisplayEntity.BlockDisplayEntity) {
				passenger.discard();
			}
		}
	}

	// War machines do not drown, burn out, get shoved, or breed.

	@Override
	public boolean canBreatheInWater() {
		return true;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	public boolean handleFallDamage(double fallDistance, float damagePerDistance, DamageSource damageSource) {
		return false;
	}

	@Override
	protected void dropExperience(ServerWorld world, Entity attacker) {
	}
}
