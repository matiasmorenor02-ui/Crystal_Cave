package com.amethystcaves.block;

import com.amethystcaves.ModBlocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WeepingVinesBlock;

/** Punta de las enredaderas: crece hacia abajo como las enredaderas lloronas. */
public class PricklyVinesBlock extends WeepingVinesBlock {
	public PricklyVinesBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected Block getBodyBlock() {
		return ModBlocks.PRICKLY_VINES_PLANT;
	}
}
