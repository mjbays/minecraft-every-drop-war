package com.dropiswar.war;

import com.dropiswar.item.WarItems;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Decides which weapon a corpse gives up, and how nasty it is. */
public final class WarArsenal {
	private WarArsenal() {
	}

	/** Which enchantment pool a weapon can roll from. */
	private enum Family {
		SWORD(List.of(Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS,
				Enchantments.FIRE_ASPECT, Enchantments.KNOCKBACK, Enchantments.LOOTING,
				Enchantments.SWEEPING_EDGE, Enchantments.UNBREAKING)),
		AXE(List.of(Enchantments.SHARPNESS, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS,
				Enchantments.FIRE_ASPECT, Enchantments.LOOTING, Enchantments.EFFICIENCY,
				Enchantments.UNBREAKING)),
		BOW(List.of(Enchantments.POWER, Enchantments.PUNCH, Enchantments.FLAME, Enchantments.UNBREAKING)),
		CROSSBOW(List.of(Enchantments.QUICK_CHARGE, Enchantments.MULTISHOT, Enchantments.PIERCING,
				Enchantments.UNBREAKING)),
		TRIDENT(List.of(Enchantments.IMPALING, Enchantments.LOYALTY, Enchantments.CHANNELING,
				Enchantments.UNBREAKING)),
		MACE(List.of(Enchantments.DENSITY, Enchantments.BREACH, Enchantments.WIND_BURST,
				Enchantments.FIRE_ASPECT, Enchantments.UNBREAKING));

		final List<RegistryKey<Enchantment>> enchantments;

		Family(List<RegistryKey<Enchantment>> enchantments) {
			this.enchantments = enchantments;
		}
	}

	private record Weapon(Item item, Family family) {
	}

	private static Weapon sword(Item item) {
		return new Weapon(item, Family.SWORD);
	}

	private static Weapon axe(Item item) {
		return new Weapon(item, Family.AXE);
	}

	private static final Map<MobTier, List<Weapon>> POOLS = Map.of(
			MobTier.CONSCRIPT, List.of(
					sword(Items.WOODEN_SWORD), axe(Items.WOODEN_AXE), sword(Items.STONE_SWORD),
					sword(WarItems.RUSTED_SHIV), new Weapon(Items.BOW, Family.BOW)),
			MobTier.GRUNT, List.of(
					sword(Items.STONE_SWORD), axe(Items.STONE_AXE), sword(Items.IRON_SWORD),
					sword(WarItems.RUSTED_SHIV), sword(WarItems.FANG_DAGGER),
					new Weapon(Items.BOW, Family.BOW)),
			MobTier.SOLDIER, List.of(
					sword(Items.IRON_SWORD), axe(Items.IRON_AXE), sword(Items.GOLDEN_SWORD),
					axe(WarItems.BONE_CLEAVER), sword(WarItems.FUSE_BLADE), sword(WarItems.FANG_DAGGER),
					new Weapon(Items.CROSSBOW, Family.CROSSBOW), new Weapon(Items.BOW, Family.BOW)),
			MobTier.ELITE, List.of(
					sword(Items.DIAMOND_SWORD), axe(Items.DIAMOND_AXE), sword(WarItems.ENDER_EDGE),
					sword(WarItems.BLAZE_LANCE), axe(WarItems.BONE_CLEAVER),
					new Weapon(Items.TRIDENT, Family.TRIDENT), new Weapon(Items.CROSSBOW, Family.CROSSBOW)),
			MobTier.WARLORD, List.of(
					sword(Items.NETHERITE_SWORD), axe(Items.NETHERITE_AXE), axe(WarItems.SIEGE_MAUL),
					sword(WarItems.ENDER_EDGE), sword(WarItems.BLAZE_LANCE),
					new Weapon(Items.MACE, Family.MACE), new Weapon(Items.TRIDENT, Family.TRIDENT)),
			MobTier.APOCALYPSE, List.of(
					sword(WarItems.OBLIVION_BLADE), axe(WarItems.SIEGE_MAUL), sword(Items.NETHERITE_SWORD),
					new Weapon(Items.MACE, Family.MACE), new Weapon(Items.TRIDENT, Family.TRIDENT))
	);

	/** The weapon a given enemy is thematically holding, dropped more often than a random roll. */
	private static final Map<String, Weapon> SIGNATURE = Map.ofEntries(
			Map.entry("minecraft:zombie", sword(WarItems.RUSTED_SHIV)),
			Map.entry("minecraft:husk", sword(WarItems.RUSTED_SHIV)),
			Map.entry("minecraft:drowned", sword(WarItems.RUSTED_SHIV)),
			Map.entry("minecraft:zombie_villager", sword(WarItems.RUSTED_SHIV)),
			Map.entry("minecraft:skeleton", axe(WarItems.BONE_CLEAVER)),
			Map.entry("minecraft:stray", axe(WarItems.BONE_CLEAVER)),
			Map.entry("minecraft:bogged", axe(WarItems.BONE_CLEAVER)),
			Map.entry("minecraft:wither_skeleton", axe(WarItems.BONE_CLEAVER)),
			Map.entry("minecraft:spider", sword(WarItems.FANG_DAGGER)),
			Map.entry("minecraft:cave_spider", sword(WarItems.FANG_DAGGER)),
			Map.entry("minecraft:creeper", sword(WarItems.FUSE_BLADE)),
			Map.entry("minecraft:enderman", sword(WarItems.ENDER_EDGE)),
			Map.entry("minecraft:endermite", sword(WarItems.ENDER_EDGE)),
			Map.entry("minecraft:shulker", sword(WarItems.ENDER_EDGE)),
			Map.entry("minecraft:blaze", sword(WarItems.BLAZE_LANCE)),
			Map.entry("minecraft:magma_cube", sword(WarItems.BLAZE_LANCE)),
			Map.entry("minecraft:ghast", sword(WarItems.BLAZE_LANCE)),
			Map.entry("minecraft:iron_golem", axe(WarItems.SIEGE_MAUL)),
			Map.entry("minecraft:ravager", axe(WarItems.SIEGE_MAUL)),
			Map.entry("minecraft:piglin_brute", axe(WarItems.SIEGE_MAUL)),
			Map.entry("minecraft:warden", sword(WarItems.OBLIVION_BLADE)),
			Map.entry("minecraft:wither", sword(WarItems.OBLIVION_BLADE)),
			Map.entry("minecraft:ender_dragon", sword(WarItems.OBLIVION_BLADE))
	);

	/**
	 * Rolls one weapon for a fallen mob.
	 *
	 * @param power enchanting budget: the mob's tier plus the current war level
	 */
	public static ItemStack forge(ServerWorld world, LivingEntity victim, MobTier tier, int power, boolean allowSignature) {
		Random random = world.getRandom();
		String id = Registries.ENTITY_TYPE.getId(victim.getType()).toString();

		Weapon weapon = null;
		if (allowSignature) {
			Weapon signature = SIGNATURE.get(id);
			double chance = Math.min(0.30D + power * 0.01D, 0.60D);
			if (signature != null && random.nextDouble() < chance) {
				weapon = signature;
			}
		}
		if (weapon == null) {
			List<Weapon> pool = POOLS.get(tier);
			weapon = pool.get(random.nextInt(pool.size()));
		}

		ItemStack stack = new ItemStack(weapon.item());
		enchant(world, stack, weapon.family(), power, random);

		if (tier.ordinal() >= MobTier.ELITE.ordinal() || weapon.item() == WarItems.OBLIVION_BLADE) {
			stack.set(DataComponentTypes.CUSTOM_NAME, Text.translatable("dropiswar.spoils",
					victim.getType().getName(), stack.getItem().getName()).formatted(tier.color));
		}

		return stack;
	}

	/** A weapon with no fallen owner — for the ground itself giving up arms. */
	public static ItemStack forgeGeneric(ServerWorld world, MobTier tier, int power) {
		Random random = world.getRandom();
		List<Weapon> pool = POOLS.get(tier);
		Weapon weapon = pool.get(random.nextInt(pool.size()));

		ItemStack stack = new ItemStack(weapon.item());
		enchant(world, stack, weapon.family(), power, random);
		return stack;
	}

	/**
	 * A weapon suitable for a living mob to carry, deliberately plainer than what it drops.
	 * Rerolls ranged weapons — a zombie handed a bow just stands there holding it.
	 */
	public static ItemStack issue(ServerWorld world, LivingEntity mob, MobTier tier, int power) {
		int budget = Math.max(0, power - 6);
		ItemStack stack = ItemStack.EMPTY;

		for (int attempt = 0; attempt < 6; attempt++) {
			stack = forge(world, mob, tier, budget, false);
			if (!RANGED.contains(stack.getItem())) {
				return stack;
			}
		}

		return new ItemStack(Items.IRON_SWORD);
	}

	private static final java.util.Set<Item> RANGED = java.util.Set.of(Items.BOW, Items.CROSSBOW, Items.TRIDENT);

	private static void enchant(ServerWorld world, ItemStack stack, Family family, int power, Random random) {
		if (power <= 2) {
			return;
		}

		int count;
		if (power < 10) {
			count = random.nextInt(2);
		} else if (power < 20) {
			count = 1 + random.nextInt(2);
		} else if (power < 32) {
			count = 2 + random.nextInt(2);
		} else {
			count = 3 + random.nextInt(2);
		}
		if (count == 0) {
			return;
		}

		Registry<Enchantment> registry = world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
		List<RegistryKey<Enchantment>> candidates = new ArrayList<>(family.enchantments);

		for (int i = 0; i < count && !candidates.isEmpty(); i++) {
			RegistryKey<Enchantment> key = candidates.remove(random.nextInt(candidates.size()));
			var entry = registry.getOptional(key);
			if (entry.isEmpty()) {
				continue;
			}

			int maxLevel = entry.get().value().getMaxLevel();
			int level = Math.max(1, Math.min(maxLevel, 1 + random.nextInt(Math.max(1, power / 8 + 1))));
			stack.addEnchantment(entry.get(), level);
		}
	}
}
