package com.dropiswar.entity;

import com.dropiswar.EveryDropIsWar;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public final class WarEntities {
	private WarEntities() {
	}

	public static final EntityType<BattleTankEntity> BATTLE_TANK = register("battle_tank",
			EntityType.Builder.create(BattleTankEntity::new, SpawnGroup.MISC)
					.dimensions(2.4F, 1.6F)
					.makeFireImmune());

	public static final EntityType<WarBlimpEntity> WAR_BLIMP = register("war_blimp",
			EntityType.Builder.create(WarBlimpEntity::new, SpawnGroup.MISC)
					.dimensions(2.6F, 3.0F));

	public static void register() {
		FabricDefaultAttributeRegistry.register(BATTLE_TANK, BattleTankEntity.createTankAttributes());
		FabricDefaultAttributeRegistry.register(WAR_BLIMP, WarBlimpEntity.createBlimpAttributes());
	}

	private static <T extends net.minecraft.entity.Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		Identifier id = EveryDropIsWar.id(name);
		RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id);
		return Registry.register(Registries.ENTITY_TYPE, id, builder.build(key));
	}
}
