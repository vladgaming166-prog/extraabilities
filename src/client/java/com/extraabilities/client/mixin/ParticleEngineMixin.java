package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.extraabilities.client.optimize.OptimizationRuntime;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleOptions;

@Mixin(ParticleEngine.class)
public class ParticleEngineMixin {
	@Inject(method = "tick", at = @At("HEAD"))
	private void extraabilities$reset(CallbackInfo ci) {
		OptimizationRuntime.resetParticles();
	}

	@Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
	private void extraabilities$budget(ParticleOptions options, double x, double y, double z, double xa, double ya, double za, CallbackInfoReturnable<Particle> cir) {
		if (OptimizationRuntime.dropParticle()) {
			cir.setReturnValue(null);
		}
	}
}
