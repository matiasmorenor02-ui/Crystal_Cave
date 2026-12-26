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
		// Clima de cherry grove y dappled forest (temperatura fría moderada, humedad muy baja,
		// rareza positiva), pero solo su núcleo, para que salga poco y en manchas chicas.
		// El "offset" hace que el bioma solo gane a la superficie cerca de la profundidad
		// media: sin él se derrama muy lejos del clima objetivo. Más offset = más raro,
		// más delgado y más ceñido a ese clima; menos offset = más común y más grande.
		output.accept(Pair.of(Climate.parameters(
				Climate.Parameter.span(-0.36F, -0.24F), // temperatura
				Climate.Parameter.span(-0.9F, -0.5F),   // humedad
				full,                                   // continentalidad
				full,                                   // erosión
				Climate.Parameter.span(0.2F, 0.9F),     // profundidad (subterráneo)
				Climate.Parameter.span(0.35F, 0.6F),    // rareza (positiva)
				0.26F), AmethystCaves.AMETHYST_CAVES));

		// Las cuevas desérticas solo se "inscriben" aquí (para que existan sus features
		// y /locate). Con offset 1.0 nunca ganan por clima: quien las coloca es
		// ClimateParameterListMixin, justo debajo de los desiertos.
		output.accept(Pair.of(Climate.parameters(
				full, full, full, full,
				Climate.Parameter.span(0.2F, 0.9F),
				full,
				1.0F), AmethystCaves.DESERT_CAVES));
	}
}
