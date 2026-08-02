package com.dropiswar.war;

import com.dropiswar.WarConfig;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;

/**
 * The new front: the ground itself is at war. Every block a player breaks surrenders
 * something for the fight — ammunition mostly, hardware regularly, an armor division rarely.
 */
public final class WarBlockDrops {
	private WarBlockDrops() {
	}

	public static void register() {
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			WarConfig config = WarConfig.get();
			if (!config.blockDropsEnabled || player.isCreative() || player.isSpectator()) {
				return;
			}
			if (!(world instanceof ServerWorld serverWorld)) {
				return;
			}
			if (serverWorld.getRandom().nextDouble() >= config.blockDropChance) {
				return;
			}

			int warLevel = WarState.warLevel();
			ItemStack drop = ModernArsenal.rollBlockDrop(serverWorld.getRandom(), warLevel);

			if (drop.isEmpty()) {
				// The melee slot of the table: forge a blade appropriate to the war so far.
				MobTier tier = tierForWarLevel(warLevel);
				drop = WarArsenal.forgeGeneric(serverWorld, tier, tier.enchantPower + warLevel * 2);
			}

			Block.dropStack(serverWorld, pos, drop);
		});
	}

	/** The ground's "tier" rises with the war level, like everything else. */
	private static MobTier tierForWarLevel(int warLevel) {
		if (warLevel < 2) return MobTier.CONSCRIPT;
		if (warLevel < 4) return MobTier.GRUNT;
		if (warLevel < 6) return MobTier.SOLDIER;
		if (warLevel < 8) return MobTier.ELITE;
		return MobTier.WARLORD;
	}
}
