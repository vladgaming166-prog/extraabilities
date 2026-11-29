package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.extraabilities.client.config.ConfigStore;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.dimension.DimensionType;

@Mixin(LightTexture.class)
public class LightTextureMixin {
	@Inject(method = "getBrightness(Lnet/minecraft/world/level/dimension/DimensionType;I)F", at = @At("HEAD"), cancellable = true)
	private static void extraabilities$fullbright(DimensionType type, int lightLevel, CallbackInfoReturnable<Float> cir) {
		if (ConfigStore.get().fullbright) {
			cir.setReturnValue(1.0F);
		}
	}

	@Inject(method = "getBrightness(FI)F", at = @At("HEAD"), cancellable = true)
	private static void extraabilities$fullbrightScale(float ambient, int lightLevel, CallbackInfoReturnable<Float> cir) {
		if (ConfigStore.get().fullbright) {
			cir.setReturnValue(1.0F);
		}
	}
}
