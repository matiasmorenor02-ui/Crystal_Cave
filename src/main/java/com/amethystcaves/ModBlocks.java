package com.amethystcaves;

import java.util.function.Function;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.AmethystBlock;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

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

	private static Block register(String name, Function<BlockBehaviour.Properties, Block> factory,
			BlockBehaviour.Properties properties) {
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, AmethystCaves.id(name));
		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, AmethystCaves.id(name));
		Block block = factory.apply(properties.setId(blockKey));
		Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
		Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().setId(itemKey)));
		return block;
	}

	public static void init() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register(content -> {
			content.accept(REINFORCED_AMETHYST);
			content.accept(REINFORCED_CRYSTAL);
			content.accept(PURPLE_ICE_CRYSTAL);
		});
	}

	private ModBlocks() {
	}
}
