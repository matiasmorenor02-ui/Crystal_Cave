package com.amethystcaves;

import java.lang.reflect.Constructor;
import java.util.Optional;
import java.util.function.Function;

import com.amethystcaves.block.PricklyVinesBlock;
import com.amethystcaves.block.PricklyVinesPlantBlock;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColoredFallingBlock;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.UntintedParticleLeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public final class ModBlocks {
	public static final Block REINFORCED_AMETHYST = register("reinforced_amethyst",
			properties -> new AmethystBlock(properties),
			BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK)
					.strength(3.0F, 9.0F)
					.requiresCorrectToolForDrops());

	public static final Block REINFORCED_CRYSTAL = register("reinforced_crystal",
			properties -> new AmethystClusterBlock(7.0F, 10.0F, properties),
			BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_CLUSTER));

	// El ice crystal del juego, teñido de morado en el cliente.
	public static final Block PURPLE_ICE_CRYSTAL = register("purple_ice_crystal",
			properties -> new AmethystClusterBlock(7.0F, 10.0F, properties),
			BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_CLUSTER));

	public static final Block ANCIENT_SAND = register("ancient_sand",
			properties -> new ColoredFallingBlock(new ColorRGBA(0xFFD6B57E), properties),
			BlockBehaviour.Properties.ofFullCopy(Blocks.SAND));

	public static final Block ARIDROCK = register("aridrock",
			RotatedPillarBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.STONE));

	// Mismo comportamiento que el pointed dripstone; crece bajo la roca árida.
	public static final Block ARIDROCK_SPIKE = register("aridrock_spike",
			properties -> createSpike(properties, ARIDROCK),
			BlockBehaviour.Properties.ofFullCopy(Blocks.POINTED_DRIPSTONE));

	public static final Block ARID_DEEPSLATE = register("arid_deepslate",
			RotatedPillarBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE));

	public static final Block DARKSLATE = register("darkslate",
			RotatedPillarBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE));

	public static final Block DARKSLATE_HEAT_LEVEL_1 = register("darkslate_heat_level_1",
			RotatedPillarBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE));

	public static final Block DARKSLATE_HEAT_LEVEL_2 = register("darkslate_heat_level_2",
			RotatedPillarBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).lightLevel(state -> 3));

	public static final Block DARKSLATE_SPIKE = register("darkslate_spike",
			properties -> createSpike(properties, DARKSLATE_HEAT_LEVEL_2),
			BlockBehaviour.Properties.ofFullCopy(Blocks.POINTED_DRIPSTONE));

	public static final Block DARKSLATE_CLUSTER = register("darkslate_cluster",
			DarkslateClusterBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).noCollision().noOcclusion().instabreak());

	public static final Block MAGMATIC_GEYSER = register("magmatic_geyser",
			MagmaticGeyserBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).noOcclusion());

	public static final Block ASPEN_LOG = register("aspen_log",
			RotatedPillarBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.BIRCH_LOG));

	public static final Block ASPEN_LEAVES = register("aspen_leaves",
			properties -> new UntintedParticleLeavesBlock(0.01F,
					ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFFD9A520),
					Optional.empty(), properties),
			BlockBehaviour.Properties.ofFullCopy(Blocks.BIRCH_LEAVES));

	public static final Block PRICKLY_VINES = register("prickly_vines",
			PricklyVinesBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.WEEPING_VINES));

	public static final Block PRICKLY_VINES_PLANT = registerWithoutItem("prickly_vines_plant",
			PricklyVinesPlantBlock::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.WEEPING_VINES_PLANT));

	public static final Block REDSTONE_CLUSTER = register("redstone_cluster",
			properties -> new AmethystClusterBlock(7.0F, 10.0F, properties),
			BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_CLUSTER));

	public static final Block ANCIENT_SANDSTONE = register("ancient_sandstone",
			Block::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE));

	public static final Block LAYERED_ANCIENT_SANDSTONE = register("layered_ancient_sandstone",
			Block::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE));

	public static final Block LAYERED_SANDSTONE = register("layered_sandstone",
			Block::new,
			BlockBehaviour.Properties.ofFullCopy(Blocks.SANDSTONE));

	// Busca el constructor de PointedDripstoneBlock por tipos, sin depender de su orden.
	private static Block createSpike(BlockBehaviour.Properties properties, Block base) {
		try {
			for (Constructor<?> constructor : PointedDripstoneBlock.class.getDeclaredConstructors()) {
				Class<?>[] types = constructor.getParameterTypes();
				Object[] args = new Object[types.length];
				boolean usable = true;

				for (int i = 0; i < types.length; i++) {
					if (types[i] == BlockBehaviour.Properties.class) {
						args[i] = properties;
					} else if (types[i] == BlockState.class) {
						args[i] = base.defaultBlockState();
					} else if (types[i] == Block.class) {
						args[i] = base;
					} else {
						usable = false;
					}
				}

				if (usable) {
					constructor.setAccessible(true);
					return (Block) constructor.newInstance(args);
				}
			}
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("No se pudo crear aridrock_spike", e);
		}

		throw new IllegalStateException("Constructor de PointedDripstoneBlock no reconocido");
	}

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory,
			BlockBehaviour.Properties properties) {
		Block block = registerWithoutItem(name, factory, properties);
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, AmethystCaves.id(name));
		Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().setId(itemKey)));
		return block;
	}

	private static Block registerWithoutItem(String name, Function<BlockBehaviour.Properties, Block> factory,
			BlockBehaviour.Properties properties) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, AmethystCaves.id(name));
		Block block = factory.apply(properties.setId(blockKey));
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
		return block;
	}

	public static void init() {
		FlammableBlockRegistry.getDefaultInstance().add(ASPEN_LOG, 5, 5);
		FlammableBlockRegistry.getDefaultInstance().add(ASPEN_LEAVES, 30, 60);

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(content -> {
			content.accept(REINFORCED_AMETHYST);
			content.accept(REINFORCED_CRYSTAL);
			content.accept(PURPLE_ICE_CRYSTAL);
			content.accept(ANCIENT_SAND);
			content.accept(ARIDROCK);
			content.accept(ARIDROCK_SPIKE);
			content.accept(ANCIENT_SANDSTONE);
			content.accept(LAYERED_ANCIENT_SANDSTONE);
			content.accept(LAYERED_SANDSTONE);
			content.accept(ARID_DEEPSLATE);
			content.accept(DARKSLATE);
			content.accept(DARKSLATE_HEAT_LEVEL_1);
			content.accept(DARKSLATE_HEAT_LEVEL_2);
			content.accept(DARKSLATE_SPIKE);
			content.accept(DARKSLATE_CLUSTER);
			content.accept(MAGMATIC_GEYSER);
			content.accept(ASPEN_LOG);
			content.accept(ASPEN_LEAVES);
			content.accept(PRICKLY_VINES);
			content.accept(REDSTONE_CLUSTER);
		});
	}

	private ModBlocks() {
	}
}
