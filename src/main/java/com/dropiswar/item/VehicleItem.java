package com.dropiswar.item;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;

import java.util.function.Supplier;

/** Deploys a war machine onto the block you click, like a boat item for armored vehicles. */
public class VehicleItem extends Item {
	private final Supplier<EntityType<? extends MobEntity>> type;

	public VehicleItem(Settings settings, Supplier<EntityType<? extends MobEntity>> type) {
		super(settings);
		this.type = type;
	}

	@Override
	public ActionResult useOnBlock(ItemUsageContext context) {
		if (!(context.getWorld() instanceof ServerWorld world)) {
			return ActionResult.SUCCESS;
		}

		BlockPos pos = context.getBlockPos().offset(context.getSide());
		MobEntity vehicle = type.get().create(world, SpawnReason.SPAWN_ITEM_USE);
		if (vehicle == null) {
			return ActionResult.FAIL;
		}

		float yaw = context.getPlayer() != null ? context.getPlayer().getYaw() : 0.0F;
		vehicle.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, yaw, 0.0F);
		world.spawnEntity(vehicle);
		world.playSound(null, pos, SoundEvents.BLOCK_ANVIL_PLACE, SoundCategory.NEUTRAL, 0.8F, 0.6F);

		context.getStack().decrementUnlessCreative(1, context.getPlayer());
		return ActionResult.SUCCESS;
	}
}
