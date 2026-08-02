package com.dropiswar.war;

import com.dropiswar.WarConfig;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;

import java.util.Set;

/**
 * The other half of a war: the enemy is armed too.
 * <p>
 * Only mobs that can plausibly hold and swing something are issued a weapon, and only if their hands
 * are empty — so a mob keeps whatever it was given across saves instead of being re-armed on every
 * chunk load.
 */
public final class WarArmory {
	private WarArmory() {
	}

	private static final Set<String> CONSCRIPTABLE = Set.of(
			"minecraft:zombie",
			"minecraft:husk",
			"minecraft:drowned",
			"minecraft:zombie_villager",
			"minecraft:zombified_piglin",
			"minecraft:piglin",
			"minecraft:piglin_brute",
			"minecraft:skeleton",
			"minecraft:stray",
			"minecraft:bogged",
			"minecraft:wither_skeleton",
			"minecraft:vindicator",
			"minecraft:pillager",
			"minecraft:evoker",
			"minecraft:illusioner",
			"minecraft:vex"
	);

	public static void register() {
		ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
			WarConfig config = WarConfig.get();
			int warLevel = WarState.warLevel();

			if (!config.armHostileMobs || warLevel < config.armMobsFromWarLevel) {
				return;
			}
			if (!(entity instanceof MobEntity mob) || !mob.getMainHandStack().isEmpty()) {
				return;
			}
			if (!CONSCRIPTABLE.contains(Registries.ENTITY_TYPE.getId(mob.getType()).toString())) {
				return;
			}

			double chance = Math.min(config.armMobChance + warLevel * 0.03D, 0.9D);
			if (world.getRandom().nextDouble() >= chance) {
				return;
			}

			MobTier tier = MobTier.of(mob);
			ItemStack weapon = WarArsenal.issue(world, mob, tier, tier.enchantPower + warLevel * 2);

			mob.equipStack(EquipmentSlot.MAINHAND, weapon);
			mob.setEquipmentDropChance(EquipmentSlot.MAINHAND, 0.08F);
		});
	}
}
