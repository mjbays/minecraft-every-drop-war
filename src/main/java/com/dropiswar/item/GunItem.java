package com.dropiswar.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

/**
 * A firearm. Fires arrow-based bullets — no client-side projectile code needed, and every
 * vanilla mechanic (shields, armor, projectile protection) keeps working against them.
 */
public class GunItem extends Item {
	/**
	 * @param damage    base projectile damage; the final hit scales with bullet speed, like arrows
	 * @param speed     muzzle velocity in blocks/tick
	 * @param pellets   projectiles per trigger pull (shotguns)
	 * @param spread    divergence in degrees; 0 is laser-straight
	 * @param cooldown  ticks between shots
	 * @param pitch     sound pitch, to tell the guns apart by ear
	 */
	public record GunStats(float damage, float speed, int pellets, float spread, int cooldown, float pitch) {
	}

	private final GunStats stats;
	private final SoundEvent sound;

	public GunItem(Settings settings, GunStats stats, SoundEvent sound) {
		super(settings);
		this.stats = stats;
		this.sound = sound;
	}

	@Override
	public ActionResult use(World world, PlayerEntity user, Hand hand) {
		ItemStack gun = user.getStackInHand(hand);

		if (user.getItemCooldownManager().isCoolingDown(gun)) {
			return ActionResult.FAIL;
		}
		if (!(world instanceof ServerWorld serverWorld)) {
			return ActionResult.SUCCESS;
		}
		if (!consumeCartridge(user)) {
			world.playSound(null, user.getBlockPos(), net.minecraft.sound.SoundEvents.BLOCK_DISPENSER_FAIL,
					SoundCategory.PLAYERS, 0.8F, 1.4F);
			return ActionResult.FAIL;
		}

		for (int i = 0; i < stats.pellets(); i++) {
			ArrowEntity bullet = new ArrowEntity(world, user, new ItemStack(Items.ARROW), gun);
			bullet.setDamage(stats.damage());
			bullet.setCritical(false);
			bullet.pickupType = PersistentProjectileEntity.PickupPermission.DISALLOWED;
			bullet.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, stats.speed(), stats.spread());
			serverWorld.spawnEntity(bullet);
		}

		world.playSound(null, user.getBlockPos(), sound, SoundCategory.PLAYERS, 1.0F, stats.pitch());
		user.getItemCooldownManager().set(gun, stats.cooldown());
		gun.damage(1, user, hand == Hand.MAIN_HAND
				? net.minecraft.entity.EquipmentSlot.MAINHAND
				: net.minecraft.entity.EquipmentSlot.OFFHAND);

		return ActionResult.SUCCESS;
	}

	private static boolean consumeCartridge(PlayerEntity user) {
		if (user.isCreative()) {
			return true;
		}

		PlayerInventory inventory = user.getInventory();
		for (int slot = 0; slot < inventory.size(); slot++) {
			if (inventory.getStack(slot).isOf(WarItems.CARTRIDGE)) {
				inventory.removeStack(slot, 1);
				return true;
			}
		}
		return false;
	}
}
