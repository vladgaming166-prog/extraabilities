package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.extraabilities.client.optimize.OptimizationRuntime;

@Mixin(targets = "net.minecraft.client.renderer.texture.SpriteContents$AnimationState")
public class AnimationStateMixin {
	@Unique
	private int extraabilities$tick;

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void extraabilities$stride(CallbackInfo ci) {
		int stride = OptimizationRuntime.animationStride();
		if (stride <= 1) {
			return;
		}
		this.extraabilities$tick++;
		if (this.extraabilities$tick % stride != 0) {
			ci.cancel();
		}
	}
}
