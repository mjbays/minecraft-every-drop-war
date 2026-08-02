package com.dropiswar.war;

import com.dropiswar.WarConfig;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableSource;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.LootTable;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Strips the vanilla loot table off the mobs whose drop is now a weapon, then hands back by hand the
 * short list of items the game is genuinely unwinnable without.
 */
public final class WarLootReplacement {
	private WarLootReplacement() {
	}

	private static final String ENTITY_PREFIX = "entities/";

	/** Bosses keep their vanilla drops — those are the reward for the fight, not chaff. */
	private static final Set<String> NEVER_SUPPRESS = Set.of(
			"minecraft:ender_dragon",
			"minecraft:wither"
	);

	private record Salvage(Item item, int min, int max, float chance) {
	}

	private static Salvage some(Item item, int min, int max) {
		return new Salvage(item, min, max, 1.0F);
	}

	private static Salvage rare(Item item, float chance) {
		return new Salvage(item, 1, 1, chance);
	}

	/**
	 * Progression-critical drops, restored even when the mob's loot table has been wiped.
	 * Without these you cannot brew, cannot reach the End, and cannot survive a raid.
	 */
	private static final Map<String, List<Salvage>> PROGRESSION = Map.ofEntries(
			Map.entry("minecraft:blaze", List.of(some(Items.BLAZE_ROD, 0, 1))),
			Map.entry("minecraft:enderman", List.of(some(Items.ENDER_PEARL, 0, 1))),
			Map.entry("minecraft:ghast", List.of(some(Items.GHAST_TEAR, 0, 1), some(Items.GUNPOWDER, 0, 2))),
			Map.entry("minecraft:shulker", List.of(rare(Items.SHULKER_SHELL, 0.5F))),
			Map.entry("minecraft:slime", List.of(some(Items.SLIME_BALL, 0, 2))),
			Map.entry("minecraft:magma_cube", List.of(some(Items.MAGMA_CREAM, 0, 1))),
			Map.entry("minecraft:creeper", List.of(some(Items.GUNPOWDER, 0, 2))),
			Map.entry("minecraft:spider", List.of(some(Items.STRING, 0, 2))),
			Map.entry("minecraft:cave_spider", List.of(some(Items.STRING, 0, 2))),
			Map.entry("minecraft:skeleton", List.of(some(Items.BONE, 0, 2), some(Items.ARROW, 0, 2))),
			Map.entry("minecraft:stray", List.of(some(Items.BONE, 0, 2), some(Items.ARROW, 0, 2))),
			Map.entry("minecraft:bogged", List.of(some(Items.BONE, 0, 2), some(Items.ARROW, 0, 2))),
			Map.entry("minecraft:wither_skeleton", List.of(some(Items.BONE, 0, 2), some(Items.COAL, 0, 1),
					rare(Items.WITHER_SKELETON_SKULL, 0.025F))),
			Map.entry("minecraft:zombie", List.of(some(Items.ROTTEN_FLESH, 0, 2))),
			Map.entry("minecraft:husk", List.of(some(Items.ROTTEN_FLESH, 0, 2))),
			Map.entry("minecraft:zombie_villager", List.of(some(Items.ROTTEN_FLESH, 0, 2))),
			Map.entry("minecraft:drowned", List.of(some(Items.ROTTEN_FLESH, 0, 2), rare(Items.NAUTILUS_SHELL, 0.03F))),
			Map.entry("minecraft:phantom", List.of(some(Items.PHANTOM_MEMBRANE, 0, 1))),
			Map.entry("minecraft:witch", List.of(some(Items.REDSTONE, 0, 2), some(Items.GLOWSTONE_DUST, 0, 2),
					some(Items.GUNPOWDER, 0, 1))),
			Map.entry("minecraft:guardian", List.of(some(Items.PRISMARINE_SHARD, 0, 2),
					rare(Items.PRISMARINE_CRYSTALS, 0.4F))),
			Map.entry("minecraft:elder_guardian", List.of(some(Items.PRISMARINE_SHARD, 1, 3),
					some(Items.PRISMARINE_CRYSTALS, 0, 1), some(Items.WET_SPONGE, 1, 1))),
			Map.entry("minecraft:evoker", List.of(some(Items.TOTEM_OF_UNDYING, 1, 1), some(Items.EMERALD, 0, 1))),
			Map.entry("minecraft:ravager", List.of(some(Items.SADDLE, 1, 1))),
			Map.entry("minecraft:hoglin", List.of(some(Items.PORKCHOP, 2, 4), some(Items.LEATHER, 0, 1))),
			Map.entry("minecraft:zoglin", List.of(some(Items.ROTTEN_FLESH, 1, 3))),
			Map.entry("minecraft:strider", List.of(some(Items.STRING, 2, 5))),
			Map.entry("minecraft:warden", List.of(some(Items.SCULK_CATALYST, 1, 1)))
	);

	public static void register() {
		LootTableEvents.REPLACE.register((key, original, source, registries) -> {
			if (source != LootTableSource.VANILLA) {
				return null;
			}

			Identifier id = key.getValue();
			if (!id.getPath().startsWith(ENTITY_PREFIX)) {
				return null;
			}

			Optional<EntityType<?>> type = entityTypeFor(id);
			if (type.isPresent() && suppresses(type.get())) {
				return LootTable.EMPTY;
			}

			return null;
		});
	}

	/** True when this mob's vanilla loot table has been wiped in favour of a weapon drop. */
	public static boolean suppresses(EntityType<?> type) {
		WarConfig config = WarConfig.get();
		String id = Registries.ENTITY_TYPE.getId(type).toString();

		if (NEVER_SUPPRESS.contains(id)) {
			return false;
		}

		return type.getSpawnGroup() == SpawnGroup.MONSTER
				? config.replaceHostileLoot
				: config.replacePassiveLoot;
	}

	/** Re-drops the handful of items a wiped loot table would otherwise have taken with it. */
	public static void dropProgressionItems(ServerWorld world, LivingEntity victim, int looting) {
		List<Salvage> salvage = PROGRESSION.get(Registries.ENTITY_TYPE.getId(victim.getType()).toString());
		if (salvage == null) {
			return;
		}

		for (Salvage entry : salvage) {
			if (entry.chance() < 1.0F && world.getRandom().nextFloat() >= entry.chance() + looting * 0.01F) {
				continue;
			}

			int max = entry.max() + looting;
			int count = entry.min() >= max ? entry.min() : entry.min() + world.getRandom().nextInt(max - entry.min() + 1);
			if (count > 0) {
				victim.dropStack(world, new ItemStack(entry.item(), count));
			}
		}
	}

	private static Optional<EntityType<?>> entityTypeFor(Identifier lootTableId) {
		String path = lootTableId.getPath().substring(ENTITY_PREFIX.length());
		// Sheep and a few others nest per-variant tables under entities/<mob>/<variant>.
		int slash = path.indexOf('/');
		if (slash >= 0) {
			path = path.substring(0, slash);
		}

		return Registries.ENTITY_TYPE.getOptionalValue(Identifier.of(lootTableId.getNamespace(), path));
	}
}
