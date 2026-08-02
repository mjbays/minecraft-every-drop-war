package com.dropiswar.item;

import com.dropiswar.entity.BattleTankEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * Ammunition. Guns feed on it from the inventory automatically; from the driver's seat of a
 * Battle Tank, right-clicking one fires the main cannon where you're looking.
 */
public class CartridgeItem extends Item {
	public CartridgeItem(Settings settings) {
		super(settings);
	}

	@Override
	public ActionResult use(World world, PlayerEntity user, Hand hand) {
		if (!(user.getVehicle() instanceof BattleTankEntity tank)) {
			return ActionResult.PASS;
		}

		ItemStack stack = user.getStackInHand(hand);
		if (user.getItemCooldownManager().isCoolingDown(stack)) {
			return ActionResult.FAIL;
		}

		if (!world.isClient()) {
			tank.fireCannon(user.getRotationVec(1.0F));
			user.getItemCooldownManager().set(stack, 30);
			stack.decrementUnlessCreative(1, user);
		}

		return ActionResult.SUCCESS;
	}
}
