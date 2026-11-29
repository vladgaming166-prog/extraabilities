package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.extraabilities.client.optimize.SettingPolicy;

import net.minecraft.client.OptionInstance;

@Mixin(OptionInstance.class)
public class OptionInstanceMixin {
	@Inject(method = "set", at = @At("HEAD"), cancellable = true)
	private void extraabilities$lock(Object value, CallbackInfo ci) {
		if (SettingPolicy.isLocked((OptionInstance<?>) (Object) this)) {
			ci.cancel();
		}
	}
}
