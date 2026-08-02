package com.dropiswar.item;

import com.dropiswar.EveryDropIsWar;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

import java.util.List;
import java.util.function.Function;

/** The custom arsenal: one signature weapon per kind of enemy worth fearing. */
public final class WarItems {
	private WarItems() {
	}

	public static final RegistryKey<ItemGroup> WAR_GROUP = RegistryKey.of(RegistryKeys.ITEM_GROUP, EveryDropIsWar.id("war"));

	public static final Item RUSTED_SHIV = register("rusted_shiv",
			settings -> new WarWeaponItem(settings, WarEffect.BLEED),
			new Item.Settings()
					.sword(ToolMaterial.STONE, 2.0F, -1.6F)
					.component(DataComponentTypes.LORE, lore("Somebody died holding this. Now it is yours.")));

	public static final Item BONE_CLEAVER = register("bone_cleaver",
			settings -> new WarWeaponItem(settings, WarEffect.BONE_BREAK),
			new Item.Settings()
					.axe(ToolMaterial.IRON, 6.0F, -3.0F)
					.rarity(Rarity.UNCOMMON)
					.component(DataComponentTypes.LORE, lore("Cut from a skeleton, and it remembers.")));

	public static final Item FANG_DAGGER = register("fang_dagger",
			settings -> new WarWeaponItem(settings, WarEffect.VENOM),
			new Item.Settings()
					.sword(ToolMaterial.IRON, 3.0F, -1.4F)
					.rarity(Rarity.UNCOMMON)
					.component(DataComponentTypes.LORE, lore("The venom sacs are still full.")));

	public static final Item FUSE_BLADE = register("fuse_blade",
			settings -> new WarWeaponItem(settings, WarEffect.DETONATE),
			new Item.Settings()
					.sword(ToolMaterial.IRON, 4.0F, -2.4F)
					.rarity(Rarity.UNCOMMON)
					.component(DataComponentTypes.LORE, lore("Hisses quietly between swings.")));

	public static final Item ENDER_EDGE = register("ender_edge",
			settings -> new WarWeaponItem(settings, WarEffect.BLINK),
			new Item.Settings()
					.sword(ToolMaterial.DIAMOND, 5.0F, -2.2F)
					.rarity(Rarity.RARE)
					.component(DataComponentTypes.LORE, lore("Arrives before the swing does.")));

	public static final Item BLAZE_LANCE = register("blaze_lance",
			settings -> new WarWeaponItem(settings, WarEffect.IMMOLATE),
			new Item.Settings()
					.sword(ToolMaterial.DIAMOND, 5.0F, -2.8F)
					.fireproof()
					.rarity(Rarity.RARE)
					.component(DataComponentTypes.LORE, lore("Forged in a place with no water.")));

	public static final Item SIEGE_MAUL = register("siege_maul",
			settings -> new WarWeaponItem(settings, WarEffect.SHOCKWAVE),
			new Item.Settings()
					.axe(ToolMaterial.NETHERITE, 9.0F, -3.4F)
					.rarity(Rarity.RARE)
					.component(DataComponentTypes.LORE, lore("Swung once. The village is still flat.")));

	public static final Item OBLIVION_BLADE = register("oblivion_blade",
			settings -> new WarWeaponItem(settings, WarEffect.LIFESTEAL),
			new Item.Settings()
					.sword(ToolMaterial.NETHERITE, 7.0F, -2.4F)
					.fireproof()
					.rarity(Rarity.EPIC)
					.component(DataComponentTypes.LORE, lore("It is not finished with you either.")));

	/** Every custom weapon, in roughly ascending order of how badly you want one. */
	public static final List<Item> ARSENAL = List.of(
			RUSTED_SHIV, BONE_CLEAVER, FANG_DAGGER, FUSE_BLADE,
			ENDER_EDGE, BLAZE_LANCE, SIEGE_MAUL, OBLIVION_BLADE);

	// --- Modern warfare ------------------------------------------------------

	public static final Item CARTRIDGE = register("cartridge",
			CartridgeItem::new,
			new Item.Settings().maxCount(64)
					.component(DataComponentTypes.LORE, lore("Feeds the guns. From a tank seat, fires the cannon.")));

	public static final Item SERVICE_PISTOL = register("service_pistol",
			settings -> new GunItem(settings,
					new GunItem.GunStats(2.0F, 3.0F, 1, 1.0F, 12, 1.5F),
					net.minecraft.sound.SoundEvents.ITEM_CROSSBOW_SHOOT),
			new Item.Settings().maxCount(1).maxDamage(250)
					.component(DataComponentTypes.LORE, lore("Standard issue. Nothing about this war is standard.")));

	public static final Item TRENCH_SMG = register("trench_smg",
			settings -> new GunItem(settings,
					new GunItem.GunStats(1.5F, 3.0F, 1, 4.0F, 3, 1.8F),
					net.minecraft.sound.SoundEvents.ITEM_CROSSBOW_SHOOT),
			new Item.Settings().maxCount(1).maxDamage(400).rarity(Rarity.UNCOMMON)
					.component(DataComponentTypes.LORE, lore("Sprays lead faster than you can aim it.")));

	public static final Item WAR_SHOTGUN = register("war_shotgun",
			settings -> new GunItem(settings,
					new GunItem.GunStats(1.3F, 2.6F, 6, 10.0F, 24, 0.8F),
					net.minecraft.sound.SoundEvents.ITEM_CROSSBOW_SHOOT),
			new Item.Settings().maxCount(1).maxDamage(300).rarity(Rarity.UNCOMMON)
					.component(DataComponentTypes.LORE, lore("The trench answer to every question.")));

	public static final Item MARKSMAN_RIFLE = register("marksman_rifle",
			settings -> new GunItem(settings,
					new GunItem.GunStats(4.0F, 5.0F, 1, 0.0F, 35, 1.1F),
					net.minecraft.sound.SoundEvents.ITEM_CROSSBOW_SHOOT),
			new Item.Settings().maxCount(1).maxDamage(200).rarity(Rarity.RARE)
					.component(DataComponentTypes.LORE, lore("One shot. Make the paperwork worth it.")));

	public static final Item FIELD_MEDKIT = register("field_medkit",
			settings -> new MedKitItem(settings, 8.0F, 100, 1, false),
			new Item.Settings().maxCount(16)
					.component(DataComponentTypes.LORE, lore("Gauze, morphine, and optimism.")));

	public static final Item SURGEON_KIT = register("surgeon_kit",
			settings -> new MedKitItem(settings, 20.0F, 200, 2, true),
			new Item.Settings().maxCount(4).rarity(Rarity.RARE)
					.component(DataComponentTypes.LORE, lore("A field hospital in a satchel.")));

	public static final Item BATTLE_TANK = register("battle_tank",
			settings -> new VehicleItem(settings, () -> com.dropiswar.entity.WarEntities.BATTLE_TANK),
			new Item.Settings().maxCount(1).rarity(Rarity.EPIC)
					.component(DataComponentTypes.LORE, lore("Some assembly required. Assembly not included.")));

	public static final Item WAR_BLIMP = register("war_blimp",
			settings -> new VehicleItem(settings, () -> com.dropiswar.entity.WarEntities.WAR_BLIMP),
			new Item.Settings().maxCount(1).rarity(Rarity.EPIC)
					.component(DataComponentTypes.LORE, lore("Death from above, at a leisurely pace.")));

	/** The modern half of the armory, for drop pools and the creative tab. */
	public static final List<Item> MODERN = List.of(
			CARTRIDGE, SERVICE_PISTOL, TRENCH_SMG, WAR_SHOTGUN, MARKSMAN_RIFLE,
			FIELD_MEDKIT, SURGEON_KIT, BATTLE_TANK, WAR_BLIMP);

	public static void register() {
		Registry.register(Registries.ITEM_GROUP, WAR_GROUP, FabricItemGroup.builder()
				.icon(() -> new ItemStack(SIEGE_MAUL))
				.displayName(Text.translatable("itemGroup.dropiswar.war"))
				.build());

		ItemGroupEvents.modifyEntriesEvent(WAR_GROUP).register(entries -> {
			ARSENAL.forEach(entries::add);
			MODERN.forEach(entries::add);
		});
	}

	private static Item register(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
		Identifier id = EveryDropIsWar.id(name);
		RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, id);
		return Registry.register(Registries.ITEM, id, factory.apply(settings.registryKey(key)));
	}

	private static LoreComponent lore(String line) {
		return new LoreComponent(List.of(Text.literal(line).formatted(Formatting.DARK_GRAY, Formatting.ITALIC)));
	}
}
