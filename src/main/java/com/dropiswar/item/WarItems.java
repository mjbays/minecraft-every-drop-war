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

	public static void register() {
		Registry.register(Registries.ITEM_GROUP, WAR_GROUP, FabricItemGroup.builder()
				.icon(() -> new ItemStack(SIEGE_MAUL))
				.displayName(Text.translatable("itemGroup.dropiswar.war"))
				.build());

		ItemGroupEvents.modifyEntriesEvent(WAR_GROUP).register(entries -> ARSENAL.forEach(entries::add));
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
