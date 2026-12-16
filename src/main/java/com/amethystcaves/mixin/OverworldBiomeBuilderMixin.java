package com.amethystcaves.mixin;

import java.util.function.Consumer;

import com.amethystcaves.AmethystCaves;
import com.mojang.datafixers.util.Pair;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.OverworldBiomeBuilder;

@Mixin(OverworldBiomeBuilder.class)
public class OverworldBiomeBuilderMixin {
	@Inject(method = "addBiomes", at = @At("TAIL"))
	private void amethystcaves$addAmethystCaves(
			Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> output, CallbackInfo ci) {
		Climate.Parameter full = Climate.Parameter.span(-1.0F, 1.0F);
		// Ajusta estos rangos para que el bioma sea más o menos común.
		output.accept(Pair.of(Climate.parameters(
				Climate.Parameter.span(-0.45F, 0.55F), // temperatura
				Climate.Parameter.span(-1.0F, -0.35F), // humedad
				Climate.Parameter.span(-0.11F, 0.8F),  // continentalidad
				full,                                  // erosión
				Climate.Parameter.span(0.2F, 0.9F),    // profundidad (subterráneo)
				full,                                  // rareza
				0.0F), AmethystCaves.AMETHYST_CAVES));
	}
}
