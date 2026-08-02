package com.dropiswar.war;

import com.dropiswar.WarConfig;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;

/** The heart of it: something dies, something armed hits the ground. */
public final class WarDropHandler {
	private WarDropHandler() {
	}

	public static void register() {
		WarWeaponEffects.register();
		ServerLivingEntityEvents.AFTER_DEATH.register(WarDropHandler::onDeath);
	}

	private static void onDeath(LivingEntity entity, DamageSource source) {
		if (!(entity.getEntityWorld() instanceof ServerWorld world) || !(entity instanceof MobEntity)) {
			return;
		}
		// War machines drop their wreckage instead.
		if (entity instanceof com.dropiswar.entity.WarVehicleEntity) {
			return;
		}

		WarConfig config = WarConfig.get();
		WarState.recordKill();

		PlayerEntity killer = source.getAttacker() instanceof PlayerEntity player ? player : null;
		int looting = killer == null ? 0 : lootingLevel(world, killer);

		if (config.keepProgressionDrops && WarLootReplacement.suppresses(entity.getType())) {
			WarLootReplacement.dropProgressionItems(world, entity, looting);
		}

		if (!config.weaponDropsEnabled || (!config.dropOnAnyDeath && killer == null)) {
			return;
		}

		boolean hostile = entity.getType().getSpawnGroup() == SpawnGroup.MONSTER;
		if (!hostile) {
			if (!config.passiveMobsDropWeapons || world.getRandom().nextDouble() >= config.passiveMobDropChance) {
				return;
			}
		}

		MobTier tier = MobTier.of(entity);
		int warLevel = WarState.warLevel();
		int power = tier.enchantPower + warLevel * 3 + looting * 2 + (killer != null ? 2 : 0);

		int count = 1;
		double bonusChance = 0.12D + warLevel * 0.03D + looting * 0.05D;
		for (int i = 0; i < config.maxBonusDrops; i++) {
			if (world.getRandom().nextDouble() < bonusChance) {
				count++;
			}
		}
		// A dead warlord should look like a dead warlord.
		if (tier == MobTier.APOCALYPSE) {
			count += 5;
		} else if (tier == MobTier.WARLORD) {
			count += 1;
		}

		for (int i = 0; i < count; i++) {
			entity.dropStack(world, WarArsenal.forge(world, entity, tier, power, true));
		}

		// Modern hardware rides along: ammunition, firearms, medicine — and from the
		// worst things in the world, an armor division.
		double modernChance = tier == MobTier.APOCALYPSE ? 1.0D : 0.2D + warLevel * 0.02D;
		if (world.getRandom().nextDouble() < modernChance) {
			entity.dropStack(world, ModernArsenal.rollMobBonus(world.getRandom(), tier, warLevel));
		}
	}

	private static int lootingLevel(ServerWorld world, PlayerEntity player) {
		return world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT)
				.getOptional(Enchantments.LOOTING)
				.map(entry -> EnchantmentHelper.getLevel(entry, player.getMainHandStack()))
				.orElse(0);
	}
}
