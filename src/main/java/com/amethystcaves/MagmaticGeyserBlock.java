package com.amethystcaves;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** Géiser que suelta humo como una fogata. */
public class MagmaticGeyserBlock extends Block implements EntityBlock {
	public MagmaticGeyserBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MagmaticGeyserBlockEntity(pos, state);
	}

	@Override
	@SuppressWarnings("unchecked")
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		if (!level.isClientSide() || type != MagmaticGeyserBlockEntity.TYPE) {
			return null;
		}

		BlockEntityTicker<MagmaticGeyserBlockEntity> ticker = MagmaticGeyserBlockEntity::clientTick;
		return (BlockEntityTicker<T>) ticker;
	}
}
