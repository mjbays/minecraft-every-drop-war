package com.dropiswar.war;

import com.dropiswar.EveryDropIsWar;
import com.dropiswar.WarConfig;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.WorldSavePath;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The world's running body count and the war level it has earned.
 * <p>
 * Stored next to the save rather than in player data — the war belongs to the world, not to whoever
 * happens to be logged in.
 */
public final class WarState {
	private WarState() {
	}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static Data data = new Data();
	private static MinecraftServer server;

	private static class Data {
		long kills = 0L;
		int warLevel = 0;
	}

	public static void register() {
		ServerLifecycleEvents.SERVER_STARTED.register(WarState::load);
		ServerLifecycleEvents.SERVER_STOPPING.register(s -> save());
	}

	public static int warLevel() {
		return data.warLevel;
	}

	public static long kills() {
		return data.kills;
	}

	public static void setWarLevel(int level) {
		data.warLevel = Math.max(0, level);
		save();
	}

	/** Records a death and escalates the war if the body count crossed the next threshold. */
	public static void recordKill() {
		WarConfig config = WarConfig.get();
		data.kills++;

		if (!config.escalationEnabled || data.warLevel >= config.maxWarLevel) {
			return;
		}

		int perLevel = Math.max(1, config.killsPerWarLevel);
		int earned = (int) Math.min(data.kills / perLevel, config.maxWarLevel);
		if (earned > data.warLevel) {
			data.warLevel = earned;
			onEscalate();
		}
	}

	private static void onEscalate() {
		save();

		if (!WarConfig.get().announceEscalation || server == null) {
			return;
		}

		server.getPlayerManager().broadcast(
				Text.translatable("dropiswar.escalation", data.warLevel).formatted(Formatting.RED, Formatting.BOLD),
				false);
	}

	private static Path file(MinecraftServer s) {
		return s.getSavePath(WorldSavePath.ROOT).resolve("data").resolve("every_drop_is_war.json");
	}

	private static void load(MinecraftServer s) {
		server = s;
		data = new Data();

		Path path = file(s);
		try {
			if (Files.exists(path)) {
				Data loaded = GSON.fromJson(Files.readString(path), Data.class);
				if (loaded != null) {
					data = loaded;
				}
			}
		} catch (Exception e) {
			EveryDropIsWar.LOGGER.error("Could not read war state from {}", path, e);
		}

		EveryDropIsWar.LOGGER.info("War level {} ({} confirmed kills)", data.warLevel, data.kills);
	}

	public static void save() {
		if (server == null) {
			return;
		}

		Path path = file(server);
		try {
			Files.createDirectories(path.getParent());
			Files.writeString(path, GSON.toJson(data));
		} catch (Exception e) {
			EveryDropIsWar.LOGGER.error("Could not write war state to {}", path, e);
		}
	}
}
