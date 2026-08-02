package com.dropiswar.item;

import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/** Battlefield medicine: instant heal plus a short regeneration, on a shared cooldown. */
public class MedKitItem extends Item {
	private final float heal;
	private final int regenTicks;
	private final int regenAmplifier;
	private final boolean clearsHarm;

	public MedKitItem(Settings settings, float heal, int regenTicks, int regenAmplifier, boolean clearsHarm) {
		super(settings);
		this.heal = heal;
		this.regenTicks = regenTicks;
		this.regenAmplifier = regenAmplifier;
		this.clearsHarm = clearsHarm;
	}

	@Override
	public ActionResult use(World world, PlayerEntity user, Hand hand) {
		ItemStack stack = user.getStackInHand(hand);

		if (user.getItemCooldownManager().isCoolingDown(stack)) {
			return ActionResult.FAIL;
		}
		if (user.getHealth() >= user.getMaxHealth() && !clearsHarm) {
			return ActionResult.FAIL;
		}

		if (!world.isClient()) {
			user.heal(heal);
			user.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, regenTicks, regenAmplifier));
			if (clearsHarm) {
				user.removeStatusEffect(StatusEffects.POISON);
				user.removeStatusEffect(StatusEffects.WITHER);
				user.setOnFire(false);
				user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 600, 1));
			}

			world.playSound(null, user.getBlockPos(), SoundEvents.ITEM_BOTTLE_FILL_DRAGONBREATH,
					SoundCategory.PLAYERS, 1.0F, 1.2F);
			user.getItemCooldownManager().set(stack, clearsHarm ? 200 : 80);
			stack.decrementUnlessCreative(1, user);
		}

		return ActionResult.SUCCESS;
	}
}
