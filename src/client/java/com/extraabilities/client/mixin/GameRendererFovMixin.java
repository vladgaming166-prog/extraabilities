package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.extraabilities.client.input.EaKeyMappings;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;

@Mixin(GameRenderer.class)
public class GameRendererFovMixin {
	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void extraabilities$zoom(Camera camera, float partialTick, boolean applyFov, CallbackInfoReturnable<Float> cir) {
		if (applyFov && EaKeyMappings.zooming()) {
			cir.setReturnValue(Math.min(cir.getReturnValueF(), 20.0F));
		}
	}
}
