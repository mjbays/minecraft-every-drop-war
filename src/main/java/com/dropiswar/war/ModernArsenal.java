package com.dropiswar.war;

import com.dropiswar.item.WarItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.random.Random;

import java.util.List;

/** The modern half of the war economy: firearms, field medicine, and armor divisions. */
public final class ModernArsenal {
	private ModernArsenal() {
	}

	/** Guns from workhorse to prize, indexed by how spoiled the roll is. */
	private static final List<Item> GUNS = List.of(
			WarItems.SERVICE_PISTOL, WarItems.TRENCH_SMG, WarItems.WAR_SHOTGUN, WarItems.MARKSMAN_RIFLE);

	/**
	 * What a broken block coughs up. Weighted so digging stays playable: mostly ammunition,
	 * a steady trickle of hardware, and once in a very long while an armor division.
	 */
	public static ItemStack rollBlockDrop(Random random, int warLevel) {
		double roll = random.nextDouble() * 100.0D;

		if (roll < 44.0D) {
			return new ItemStack(WarItems.CARTRIDGE, 2 + random.nextInt(5));
		}
		if (roll < 56.0D) {
			return new ItemStack(WarItems.CARTRIDGE, 8 + random.nextInt(9));
		}
		if (roll < 70.0D) {
			// A melee weapon from the tier the war has earned.
			return ItemStack.EMPTY; // caller forges it; see WarBlockDrops
		}
		if (roll < 84.0D) {
			return new ItemStack(gun(random, warLevel));
		}
		if (roll < 94.0D) {
			return new ItemStack(WarItems.FIELD_MEDKIT);
		}
		if (roll < 98.0D) {
			return new ItemStack(WarItems.SURGEON_KIT);
		}
		if (roll < 99.5D) {
			return new ItemStack(random.nextBoolean() ? WarItems.MARKSMAN_RIFLE : WarItems.WAR_SHOTGUN);
		}
		return new ItemStack(random.nextBoolean() ? WarItems.BATTLE_TANK : WarItems.WAR_BLIMP);
	}

	/** Bonus modern hardware from a corpse, on top of its melee drop. */
	public static ItemStack rollMobBonus(Random random, MobTier tier, int warLevel) {
		// The Warden's estate includes an armor division.
		if (tier == MobTier.APOCALYPSE) {
			return new ItemStack(random.nextBoolean() ? WarItems.BATTLE_TANK : WarItems.WAR_BLIMP);
		}
		if (tier == MobTier.WARLORD && random.nextDouble() < 0.05D) {
			return new ItemStack(random.nextBoolean() ? WarItems.BATTLE_TANK : WarItems.WAR_BLIMP);
		}

		double roll = random.nextDouble();
		if (roll < 0.45D) {
			return new ItemStack(WarItems.CARTRIDGE, 3 + random.nextInt(6));
		}
		if (roll < 0.75D) {
			return new ItemStack(gun(random, tier.enchantPower / 4 + warLevel));
		}
		return new ItemStack(random.nextDouble() < 0.8D ? WarItems.FIELD_MEDKIT : WarItems.SURGEON_KIT);
	}

	/** Better guns as the quality score climbs; a pistol is never off the table. */
	private static Item gun(Random random, int quality) {
		int ceiling = Math.min(GUNS.size(), 1 + quality / 4 + (random.nextDouble() < 0.15D ? 1 : 0));
		return GUNS.get(random.nextInt(Math.max(1, ceiling)));
	}
}
