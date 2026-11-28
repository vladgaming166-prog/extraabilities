package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.extraabilities.client.optimize.OptimizationApplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

@Mixin(Options.class)
public class OptionsLoadMixin {
	@Inject(method = "load", at = @At("RETURN"))
	private void extraabilities$reapply(CallbackInfo ci) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft != null && minecraft.options == (Object) this) {
			OptimizationApplier.apply();
		}
	}
}
