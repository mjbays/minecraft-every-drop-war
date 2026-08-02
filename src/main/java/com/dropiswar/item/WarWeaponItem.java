package com.dropiswar.item;

import net.minecraft.item.Item;

/**
 * A named weapon looted from a specific kind of enemy. The behaviour itself lives in
 * {@link com.dropiswar.war.WarWeaponEffects} so that mobs wielding these weapons get the same
 * effects the player does.
 */
public class WarWeaponItem extends Item {
	private final WarEffect effect;

	public WarWeaponItem(Settings settings, WarEffect effect) {
		super(settings);
		this.effect = effect;
	}

	public WarEffect getEffect() {
		return this.effect;
	}
}
