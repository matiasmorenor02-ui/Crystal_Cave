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
		// Bajo bosques y bosques oscuros. La temperatura y la humedad varían muy
		// despacio, así que cada zona es grande. Estrecha los rangos para hacerla más rara.
		output.accept(Pair.of(Climate.parameters(
				Climate.Parameter.span(-0.15F, 0.2F),  // temperatura
				Climate.Parameter.span(0.0F, 0.65F),   // humedad
				Climate.Parameter.span(0.03F, 0.8F),   // continentalidad (tierra adentro)
				full,                                  // erosión
				Climate.Parameter.span(0.2F, 0.9F),    // profundidad (subterráneo)
				full,                                  // rareza
				0.0F), AmethystCaves.AMETHYST_CAVES));
	}
}
