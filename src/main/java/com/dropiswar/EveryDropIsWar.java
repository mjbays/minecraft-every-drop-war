package com.dropiswar;

import com.dropiswar.entity.WarEntities;
import com.dropiswar.item.WarItems;
import com.dropiswar.war.WarArmory;
import com.dropiswar.war.WarBlockDrops;
import com.dropiswar.war.WarCommand;
import com.dropiswar.war.WarDropHandler;
import com.dropiswar.war.WarLootReplacement;
import com.dropiswar.war.WarState;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EveryDropIsWar implements ModInitializer {
	public static final String MOD_ID = "dropiswar";
	public static final Logger LOGGER = LoggerFactory.getLogger("Every Drop Is War");

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		WarConfig.load();
		WarItems.register();
		WarEntities.register();
		WarState.register();
		WarBlockDrops.register();
		WarLootReplacement.register();
		WarDropHandler.register();
		WarArmory.register();
		WarCommand.register();

		LOGGER.info("The war has begun. Every drop is a weapon.");
	}
}
