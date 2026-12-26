package com.amethystcaves.worldgen;

import java.util.Arrays;

import com.amethystcaves.AmethystCaves;
import com.amethystcaves.ModBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.ChunkAccess;

/** Anillos irregulares de calor alrededor de los lagos de lava de la deepslate. */
public final class LavaHeatRings {
	// Radio exterior de cada anillo, en bloques desde la lava.
	private static final float MAGMA = 3.0F;
	private static final float LEVEL_2 = 6.0F;
	private static final float LEVEL_1 = 9.0F;
	private static final float DARKSLATE = 12.5F;

	private static final int MAX_Y = 8;
	/** Lava de superficie necesaria en un cuadrado de 5x5 para contar como lago. */
	private static final int MIN_LAKE_BLOCKS = 9;
	// No subir de 15: la decoración solo puede leer los chunks vecinos.
	private static final int MARGIN = 15;
	private static final int WIDTH = 16 + MARGIN * 2;

	private static final TagKey<Block> REPLACEABLE =
			TagKey.create(Registries.BLOCK, AmethystCaves.id("heat_replaceable"));

	public static void apply(WorldGenLevel level, ChunkAccess chunk) {
		int minX = chunk.getPos().getMinBlockX() - MARGIN;
		int minZ = chunk.getPos().getMinBlockZ() - MARGIN;
		int minY = level.getMinY() + 1;
		int height = MAX_Y + MARGIN - minY + 1;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

		boolean[] surface = new boolean[WIDTH * WIDTH * height];
		for (int x = 0; x < WIDTH; x++) {
			for (int z = 0; z < WIDTH; z++) {
				for (int y = 0; y < height && minY + y <= MAX_Y; y++) {
					if (isLava(level, pos.set(minX + x, minY + y, minZ + z))
							&& level.getBlockState(pos.set(minX + x, minY + y + 1, minZ + z)).isAir()) {
						surface[index(x, y, z, height)] = true;
					}
				}
			}
		}

		float[] distance = new float[surface.length];
		Arrays.fill(distance, 1000.0F);
		boolean found = false;
		for (int x = 0; x < WIDTH; x++) {
			for (int z = 0; z < WIDTH; z++) {
				for (int y = 0; y < height; y++) {
					if (surface[index(x, y, z, height)] && isLake(surface, x, y, z, height)) {
						distance[index(x, y, z, height)] = 0.0F;
						found = true;
					}
				}
			}
		}
		if (!found) {
			return;
		}

		spread(distance, height, 1);
		spread(distance, height, -1);

		long seed = level.getSeed();
		for (int x = MARGIN; x < MARGIN + 16; x++) {
			for (int z = MARGIN; z < MARGIN + 16; z++) {
				for (int y = 0; y < height && minY + y <= MAX_Y; y++) {
					float d = distance[index(x, y, z, height)];
					if (d > DARKSLATE + 4.0F) {
						continue;
					}

					int wx = minX + x;
					int wy = minY + y;
					int wz = minZ + z;
					if (!level.getBlockState(pos.set(wx, wy, wz)).is(REPLACEABLE) || !isExposed(level, wx, wy, wz)) {
						continue;
					}

					// Ruido grande para la forma y uno chico para el borde.
					d += noise(seed, wx / 6.0F, wy / 6.0F, wz / 6.0F) * 3.5F
							+ noise(seed + 1L, wx / 2.0F, wy / 2.0F, wz / 2.0F) * 1.0F;

					Block block;
					if (d <= MAGMA) {
						block = Blocks.MAGMA_BLOCK;
					} else if (d <= LEVEL_2) {
						block = ModBlocks.DARKSLATE_HEAT_LEVEL_2;
					} else if (d <= LEVEL_1) {
						block = ModBlocks.DARKSLATE_HEAT_LEVEL_1;
					} else if (d <= DARKSLATE) {
						block = ModBlocks.DARKSLATE;
					} else {
						continue;
					}
					level.setBlock(pos.set(wx, wy, wz), block.defaultBlockState(), 2);
					decorate(level, block, new BlockPos(wx, wy, wz), noise(seed + 2L, wx * 7.31F, wy * 7.31F, wz * 7.31F),
							(wx * 73428767 ^ wy * 9122719 ^ wz * 438289) ^ (int) seed);
				}
			}
		}
	}

	/** Pone cúmulos, espeleotemas y géiseres sobre su propio anillo. */
	private static void decorate(WorldGenLevel level, Block ground, BlockPos pos, float cluster, int hash) {
		int roll = Math.floorMod(hash ^ (hash >>> 15), 1000);
		BlockPos above = pos.above();

		if (ground == ModBlocks.DARKSLATE_HEAT_LEVEL_1) {
			if (roll < (cluster > 0.2F ? 200 : 40) && level.getBlockState(above).isAir()) {
				level.setBlock(above, ModBlocks.DARKSLATE_CLUSTER.defaultBlockState(), 2);
			}
		} else if (ground == ModBlocks.DARKSLATE_HEAT_LEVEL_2) {
			if (roll < 12 && level.getBlockState(above).isAir()) {
				level.setBlock(above, ModBlocks.MAGMATIC_GEYSER.defaultBlockState(), 2);
			} else if (roll < 100) {
				spike(level, pos, Direction.UP, 1 + roll % 3);
				spike(level, pos, Direction.DOWN, 1 + roll % 3);
			}
		}
	}

	private static void spike(WorldGenLevel level, BlockPos ground, Direction direction, int length) {
		int space = 0;
		while (space < length && level.getBlockState(ground.relative(direction, space + 1)).isAir()) {
			space++;
		}

		for (int i = 0; i < space; i++) {
			String thickness = i == space - 1 ? "tip" : i == space - 2 ? "frustum" : "base";
			BlockState state = with(ModBlocks.DARKSLATE_SPIKE.defaultBlockState(), "thickness", thickness);
			level.setBlock(ground.relative(direction, i + 1),
					with(state, "vertical_direction", direction.getSerializedName()), 2);
		}
	}

	private static BlockState with(BlockState state, String name, String value) {
		return withValue(state, state.getBlock().getStateDefinition().getProperty(name), value);
	}

	private static <T extends Comparable<T>> BlockState withValue(BlockState state, Property<T> property, String value) {
		return state.setValue(property, property.getValue(value).orElseThrow());
	}

	private static int index(int x, int y, int z, int height) {
		return (x * WIDTH + z) * height + y;
	}

	private static boolean isLava(WorldGenLevel level, BlockPos pos) {
		return level.getFluidState(pos).is(FluidTags.LAVA);
	}

	private static boolean isExposed(WorldGenLevel level, int x, int y, int z) {
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int[][] sides = { { 1, 0, 0 }, { -1, 0, 0 }, { 0, 1, 0 }, { 0, -1, 0 }, { 0, 0, 1 }, { 0, 0, -1 } };
		for (int[] side : sides) {
			BlockState state = level.getBlockState(pos.set(x + side[0], y + side[1], z + side[2]));
			if (state.isAir() || state.getFluidState().is(FluidTags.LAVA)) {
				return true;
			}
		}
		return false;
	}

	private static boolean isLake(boolean[] surface, int x, int y, int z, int height) {
		int count = 0;
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				int nx = x + dx;
				int nz = z + dz;
				if (nx >= 0 && nx < WIDTH && nz >= 0 && nz < WIDTH && surface[index(nx, y, nz, height)]) {
					count++;
				}
			}
		}
		return count >= MIN_LAKE_BLOCKS;
	}

	// Distancia aproximada en 3D (dos pasadas), para subir por paredes y techos.
	private static void spread(float[] distance, int height, int direction) {
		for (int i = 0; i < WIDTH; i++) {
			int x = direction > 0 ? i : WIDTH - 1 - i;
			for (int k = 0; k < WIDTH; k++) {
				int z = direction > 0 ? k : WIDTH - 1 - k;
				for (int j = 0; j < height; j++) {
					int y = direction > 0 ? j : height - 1 - j;
					int here = index(x, y, z, height);
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							for (int dy = -1; dy <= 1; dy++) {
								int nx = x + dx;
								int ny = y + dy;
								int nz = z + dz;
								if (nx < 0 || nx >= WIDTH || ny < 0 || ny >= height || nz < 0 || nz >= WIDTH) {
									continue;
								}
								// El paso vertical cuesta menos, así llega mejor al techo.
								float step = (float) Math.sqrt(dx * dx + dz * dz + dy * dy * 0.64F);
								distance[here] = Math.min(distance[here], distance[index(nx, ny, nz, height)] + step);
							}
						}
					}
				}
			}
		}
	}

	// Ruido de valores suave entre -1 y 1.
	private static float noise(long seed, float x, float y, float z) {
		int x0 = (int) Math.floor(x);
		int y0 = (int) Math.floor(y);
		int z0 = (int) Math.floor(z);
		float tx = x - x0;
		float ty = y - y0;
		float tz = z - z0;
		float result = 0.0F;
		for (int corner = 0; corner < 8; corner++) {
			int cx = corner & 1;
			int cy = (corner >> 1) & 1;
			int cz = (corner >> 2) & 1;
			long h = seed ^ (x0 + cx) * 341873128712L ^ (y0 + cy) * 42317861L ^ (z0 + cz) * 132897987541L;
			h = (h ^ (h >>> 30)) * 0xBF58476D1CE4E5B9L;
			h = (h ^ (h >>> 27)) * 0x94D049BB133111EBL;
			h ^= h >>> 31;
			float value = (h >>> 40) / (float) (1 << 23) - 1.0F;
			result += value * (cx == 1 ? tx : 1 - tx) * (cy == 1 ? ty : 1 - ty) * (cz == 1 ? tz : 1 - tz);
		}
		return result;
	}

	private LavaHeatRings() {
	}
}
