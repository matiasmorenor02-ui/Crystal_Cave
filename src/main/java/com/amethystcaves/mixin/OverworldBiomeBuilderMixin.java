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
		// Bajo bosques y bosques oscuros, pero solo en una franja estrecha de clima y con
		// rareza positiva (la receta del Dappled Forest): sale poco y en manchas pequeñas.
		// Ensancha los rangos para hacerlo más común, estréchalos para más raro.
		output.accept(Pair.of(Climate.parameters(
				Climate.Parameter.span(-0.12F, 0.18F), // temperatura
				Climate.Parameter.span(0.1F, 0.65F),   // humedad
				Climate.Parameter.span(0.03F, 0.8F),   // continentalidad (tierra adentro)
				full,                                  // erosión
				Climate.Parameter.span(0.2F, 0.9F),    // profundidad (subterráneo)
				Climate.Parameter.span(0.05F, 1.0F),   // rareza: solo valores positivos, como el Dappled Forest
				0.0F), AmethystCaves.AMETHYST_CAVES));
	}
}
