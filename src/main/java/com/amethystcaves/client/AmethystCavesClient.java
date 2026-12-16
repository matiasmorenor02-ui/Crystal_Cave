package com.amethystcaves.client;

import java.util.List;

import com.amethystcaves.ModBlocks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.state.BlockState;

public class AmethystCavesClient implements ClientModInitializer {
	private static final int PURPLE = 0xFFE85CF0;

	@Override
	public void onInitializeClient() {
		BlockTintSource purple = new BlockTintSource() {
			@Override
			public int color(BlockState state) {
				return PURPLE;
			}
		};
		BlockColorRegistry.register(List.of(purple), ModBlocks.PURPLE_ICE_CRYSTAL);
	}
}
