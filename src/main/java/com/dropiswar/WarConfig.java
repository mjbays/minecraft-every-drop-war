package com.dropiswar;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Plain-JSON config written to {@code config/every_drop_is_war.json} on first launch.
 */
public class WarConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static WarConfig instance = new WarConfig();

	// --- Drops ---------------------------------------------------------------

	/** Master switch: mobs drop weapons when they die. */
	public boolean weaponDropsEnabled = true;

	/** If false, only mobs killed by a player (directly or indirectly) drop weapons. */
	public boolean dropOnAnyDeath = true;

	/** Passive animals also drop weapons (a chicken handing you a sword is the joke). */
	public boolean passiveMobsDropWeapons = true;

	/** Chance (0-1) that a passive animal drops a weapon at all. Hostiles always do. */
	public double passiveMobDropChance = 0.6D;

	/** Extra weapon rolls beyond the guaranteed one, granted by luck/war level. */
	public int maxBonusDrops = 2;

	// --- Block drops ---------------------------------------------------------

	/** Breaking any block also drops something for the war effort. */
	public boolean blockDropsEnabled = true;

	/** Chance (0-1) a broken block yields a drop. 1.0 = every single block, as the meme demands. */
	public double blockDropChance = 1.0D;

	// --- Vanilla loot --------------------------------------------------------

	/** Wipe the vanilla loot table of hostile mobs — their drop IS the weapon. */
	public boolean replaceHostileLoot = true;

	/** Also wipe the loot table of passive animals. Off by default: it removes all food. */
	public boolean replacePassiveLoot = false;

	/** Hand back the handful of drops the game is unwinnable without (blaze rods, pearls, totems...). */
	public boolean keepProgressionDrops = true;

	// --- Escalation ----------------------------------------------------------

	/** The war level rises as the world's body count grows, improving every drop. */
	public boolean escalationEnabled = true;

	/** Kills required to advance one war level. */
	public int killsPerWarLevel = 150;

	/** Ceiling for the war level. */
	public int maxWarLevel = 10;

	/** Broadcast a message to everyone online when the war escalates. */
	public boolean announceEscalation = true;

	// --- Armed mobs ----------------------------------------------------------

	/** Empty-handed hostile mobs get issued a weapon when they spawn. War goes both ways. */
	public boolean armHostileMobs = true;

	/** War level at which mobs start being armed. */
	public int armMobsFromWarLevel = 1;

	/** Chance (0-1) an eligible mob spawns armed, before war-level scaling. */
	public double armMobChance = 0.35D;

	// -------------------------------------------------------------------------

	public static WarConfig get() {
		return instance;
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("every_drop_is_war.json");
	}

	public static void load() {
		Path file = path();
		try {
			if (Files.exists(file)) {
				String json = Files.readString(file);
				WarConfig loaded = GSON.fromJson(json, WarConfig.class);
				if (loaded != null) {
					instance = loaded;
				}
			}
			save();
		} catch (Exception e) {
			EveryDropIsWar.LOGGER.error("Could not read {}, falling back to defaults", file, e);
			instance = new WarConfig();
		}
	}

	public static void save() {
		Path file = path();
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, GSON.toJson(instance));
		} catch (IOException e) {
			EveryDropIsWar.LOGGER.error("Could not write {}", file, e);
		}
	}
}
