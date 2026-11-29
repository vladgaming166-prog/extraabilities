package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.extraabilities.client.config.ConfigStore;

import net.minecraft.client.renderer.ScreenEffectRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectMixin {
	@Inject(method = "renderScreenEffect", at = @At("HEAD"), cancellable = true)
	private void extraabilities$hideFire(boolean sleeping, float partialTick, SubmitNodeCollector collector, CallbackInfo ci) {
		if (ConfigStore.get().hideFireOverlay) {
			ci.cancel();
		}
	}
}
