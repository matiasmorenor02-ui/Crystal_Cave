package com.amethystcaves.mixin;

import com.amethystcaves.worldgen.LavaHeatRings;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;

@Mixin(ChunkGenerator.class)
public class ChunkGeneratorMixin {
	@Inject(method = "applyBiomeDecoration", at = @At("TAIL"))
	private void amethystcaves$heatRings(WorldGenLevel level, ChunkAccess chunk, StructureManager structures,
			CallbackInfo ci) {
		LavaHeatRings.apply(level, chunk);
	}
}
