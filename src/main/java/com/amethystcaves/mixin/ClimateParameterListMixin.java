package com.amethystcaves.mixin;

import java.util.List;

import com.amethystcaves.AmethystCaves;
import com.mojang.datafixers.util.Pair;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.Climate;

/**
 * Pone las cuevas desérticas bajo tierra en toda columna cuyo bioma de superficie sea
 * desierto, y a veces bajo badlands y manglares. En el resto no cambia nada.
 */
@Mixin(Climate.ParameterList.class)
public abstract class ClimateParameterListMixin<T> {
	/** Profundidad desde la que empieza la cueva (0.12, unos 15 bloques: bajo la arenisca; cuantizada como en Climate). */
	@Unique
	private static final long amethystcaves$MIN_DEPTH = 1200L;

	/** Fuera del desierto solo aparecen donde la rareza supera este valor (no siempre). */
	@Unique
	private static final long amethystcaves$MIN_WEIRDNESS_OUTSIDE_DESERT = 1500L;

	@Unique
	private T amethystcaves$desertCaves;

	@Shadow
	public abstract List<Pair<Climate.ParameterPoint, T>> values();

	@Shadow
	public abstract T findValue(Climate.TargetPoint target);

	@SuppressWarnings({ "unchecked", "rawtypes" })
	@Inject(method = "findValue", at = @At("RETURN"), cancellable = true)
	private void amethystcaves$underDeserts(Climate.TargetPoint target, CallbackInfoReturnable<T> cir) {
		if (target.depth() <= amethystcaves$MIN_DEPTH) {
			return;
		}

		// El deep dark (y sus ciudades antiguas) se respeta.
		if (!(cir.getReturnValue() instanceof Holder<?> found) || found.is((ResourceKey) Biomes.DEEP_DARK)) {
			return;
		}

		// Mismo clima, pero a profundidad 0: el bioma que hay en la superficie.
		// Con depth = 0 esta inyección sale al principio, así que no hay recursión.
		T surface = this.findValue(new Climate.TargetPoint(target.temperature(), target.humidity(),
				target.continentalness(), target.erosion(), 0L, target.weirdness()));

		if (!(surface instanceof Holder<?> holder)) {
			return;
		}

		boolean desert = holder.is((ResourceKey) Biomes.DESERT);
		boolean occasional = holder.is((ResourceKey) Biomes.BADLANDS)
				|| holder.is((ResourceKey) Biomes.ERODED_BADLANDS)
				|| holder.is((ResourceKey) Biomes.WOODED_BADLANDS)
				|| holder.is((ResourceKey) Biomes.MANGROVE_SWAMP);

		if (!desert && !(occasional && target.weirdness() > amethystcaves$MIN_WEIRDNESS_OUTSIDE_DESERT)) {
			return;
		}

		if (this.amethystcaves$desertCaves == null) {
			for (Pair<Climate.ParameterPoint, T> entry : this.values()) {
				if (entry.getSecond() instanceof Holder<?> candidate
						&& candidate.is((ResourceKey) AmethystCaves.DESERT_CAVES)) {
					this.amethystcaves$desertCaves = entry.getSecond();
					break;
				}
			}
		}

		if (this.amethystcaves$desertCaves != null) {
			cir.setReturnValue(this.amethystcaves$desertCaves);
		}
	}
}
