package com.amethystcaves;

import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class MagmaticGeyserBlockEntity extends BlockEntity {
	public static final BlockEntityType<MagmaticGeyserBlockEntity> TYPE = Registry.register(
			BuiltInRegistries.BLOCK_ENTITY_TYPE, AmethystCaves.id("magmatic_geyser"),
			FabricBlockEntityTypeBuilder.create(MagmaticGeyserBlockEntity::new, ModBlocks.MAGMATIC_GEYSER).build());

	public MagmaticGeyserBlockEntity(BlockPos pos, BlockState state) {
		super(TYPE, pos, state);
	}

	/** Fuerza el registro al iniciar el mod. */
	public static void init() {
	}

	// Mismos valores que el humo de una fogata.
	public static void clientTick(Level level, BlockPos pos, BlockState state, MagmaticGeyserBlockEntity geyser) {
		RandomSource random = level.getRandom();
		if (random.nextFloat() >= 0.11F) {
			return;
		}

		int count = random.nextInt(2) + 2;
		for (int i = 0; i < count; i++) {
			level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
					pos.getX() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
					pos.getY() + 1.0 + random.nextDouble() + random.nextDouble(),
					pos.getZ() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
					0.0, 0.07, 0.0);
		}
	}
}
