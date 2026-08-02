package com.dropiswar.war;

import com.dropiswar.WarConfig;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

/** {@code /war} — read the war report, or (as an operator) escalate it by hand. */
public final class WarCommand {
	private WarCommand() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
				dispatcher.register(CommandManager.literal("war")
						.executes(WarCommand::report)
						.then(CommandManager.literal("level")
								.requires(source -> CommandManager.GAMEMASTERS_CHECK.allows(source.getPermissions()))
								.then(CommandManager.argument("value", IntegerArgumentType.integer(0, 100))
										.executes(WarCommand::setLevel)))));
	}

	private static int report(com.mojang.brigadier.context.CommandContext<ServerCommandSource> context) {
		WarConfig config = WarConfig.get();
		int level = WarState.warLevel();
		long kills = WarState.kills();

		context.getSource().sendFeedback(() -> Text.translatable("dropiswar.command.report", level, kills)
				.formatted(Formatting.RED), false);

		if (config.escalationEnabled && level < config.maxWarLevel) {
			long remaining = (long) (level + 1) * config.killsPerWarLevel - kills;
			context.getSource().sendFeedback(() -> Text.translatable("dropiswar.command.next", Math.max(0L, remaining))
					.formatted(Formatting.GRAY), false);
		}

		return level;
	}

	private static int setLevel(com.mojang.brigadier.context.CommandContext<ServerCommandSource> context) {
		int value = IntegerArgumentType.getInteger(context, "value");
		WarState.setWarLevel(value);

		context.getSource().sendFeedback(() -> Text.translatable("dropiswar.command.set", value)
				.formatted(Formatting.RED), true);

		return value;
	}
}
