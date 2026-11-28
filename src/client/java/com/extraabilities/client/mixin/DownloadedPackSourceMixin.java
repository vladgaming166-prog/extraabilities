package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.resources.server.DownloadedPackSource;

@Mixin(DownloadedPackSource.class)
public abstract class DownloadedPackSourceMixin {
	@Inject(method = {"configureForServerControl", "configureForLocalWorld"}, at = @At("TAIL"))
	private void extraabilities$reject(CallbackInfo ci) {
		((DownloadedPackSource) (Object) this).rejectServerPacks();
	}
}
