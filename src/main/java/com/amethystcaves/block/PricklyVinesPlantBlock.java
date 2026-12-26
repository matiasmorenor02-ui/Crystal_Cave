package com.amethystcaves.block;

import com.amethystcaves.ModBlocks;

import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.WeepingVinesPlantBlock;

/** Tallo de las enredaderas. No tiene item propio. */
public class PricklyVinesPlantBlock extends WeepingVinesPlantBlock {
	public PricklyVinesPlantBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected GrowingPlantHeadBlock getHeadBlock() {
		return (GrowingPlantHeadBlock) ModBlocks.PRICKLY_VINES;
	}
}
