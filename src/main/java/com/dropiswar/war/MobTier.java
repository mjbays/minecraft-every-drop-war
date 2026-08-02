package com.dropiswar.war;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.Registries;
import net.minecraft.util.Formatting;

import java.util.Set;

/**
 * How dangerous a mob was, which decides how good the weapon it drops is.
 * <p>
 * Rather than hardcoding hundreds of mobs, the tier is derived from a threat score built out of the
 * mob's own attributes, so modded mobs slot in sensibly too.
 */
public enum MobTier {
	CONSCRIPT("conscript", Formatting.GRAY, 1),
	GRUNT("grunt", Formatting.WHITE, 5),
	SOLDIER("soldier", Formatting.GREEN, 12),
	ELITE("elite", Formatting.AQUA, 20),
	WARLORD("warlord", Formatting.LIGHT_PURPLE, 30),
	APOCALYPSE("apocalypse", Formatting.GOLD, 45);

	/** Mobs whose spectacle outweighs their stat block. */
	private static final Set<String> APOCALYPSE_MOBS = Set.of(
			"minecraft:wither",
			"minecraft:ender_dragon",
			"minecraft:warden"
	);

	private static final Set<String> WARLORD_MOBS = Set.of(
			"minecraft:elder_guardian",
			"minecraft:ravager",
			"minecraft:iron_golem",
			"minecraft:evoker",
			"minecraft:piglin_brute",
			"minecraft:wither_skeleton"
	);

	public final String key;
	public final Formatting color;
	/** Base enchanting power handed to weapons dropped by this tier. */
	public final int enchantPower;

	MobTier(String key, Formatting color, int enchantPower) {
		this.key = key;
		this.color = color;
		this.enchantPower = enchantPower;
	}

	public MobTier next() {
		MobTier[] values = values();
		return values[Math.min(ordinal() + 1, values.length - 1)];
	}

	public static MobTier of(LivingEntity entity) {
		String id = Registries.ENTITY_TYPE.getId(entity.getType()).toString();

		if (APOCALYPSE_MOBS.contains(id)) {
			return APOCALYPSE;
		}
		if (WARLORD_MOBS.contains(id)) {
			return WARLORD;
		}

		double score = threatScore(entity);
		if (score < 12.0D) return CONSCRIPT;
		if (score < 30.0D) return GRUNT;
		if (score < 55.0D) return SOLDIER;
		if (score < 120.0D) return ELITE;
		if (score < 260.0D) return WARLORD;
		return APOCALYPSE;
	}

	private static double threatScore(LivingEntity entity) {
		double health = entity.getMaxHealth();
		double attack = attribute(entity, EntityAttributes.ATTACK_DAMAGE);
		double armor = attribute(entity, EntityAttributes.ARMOR);
		return health + attack * 3.0D + armor * 2.0D;
	}

	private static double attribute(LivingEntity entity, net.minecraft.registry.entry.RegistryEntry<net.minecraft.entity.attribute.EntityAttribute> attribute) {
		if (entity.getAttributes().hasAttribute(attribute)) {
			return entity.getAttributeValue(attribute);
		}
		return 0.0D;
	}
}
