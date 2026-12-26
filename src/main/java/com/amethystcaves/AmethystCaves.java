package com.amethystcaves;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public class AmethystCaves implements ModInitializer {
	public static final String MOD_ID = "amethystcaves";
	public static final ResourceKey<Biome> AMETHYST_CAVES =
			ResourceKey.create(Registries.BIOME, id("amethyst_caves"));

	public static final ResourceKey<Biome> DESERT_CAVES =
			ResourceKey.create(Registries.BIOME, id("desert_caves"));

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModBlocks.init();
		MagmaticGeyserBlockEntity.init();
	}
}
