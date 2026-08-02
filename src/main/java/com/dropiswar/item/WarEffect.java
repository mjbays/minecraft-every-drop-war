package com.dropiswar.item;

/** The signature on-hit behaviour of each custom war weapon. */
public enum WarEffect {
	/** Opens a wound that keeps bleeding after the swing lands. */
	BLEED,
	/** Cracks bone: bonus damage to the undead, and the survivors limp. */
	BONE_BREAK,
	/** Venom sacs on the edge. */
	VENOM,
	/** Charges with every hit, then detonates. */
	DETONATE,
	/** Blinks the wielder behind whatever they just cut. */
	BLINK,
	/** Sets the target alight and burns hotter than fire aspect. */
	IMMOLATE,
	/** A shockwave that throws everything nearby off its feet. */
	SHOCKWAVE,
	/** Drinks the life it takes. */
	LIFESTEAL
}
