package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.extraabilities.client.optimize.MotionBlur;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;

@Mixin(Gui.class)
public class GuiMotionBlurMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void extraabilities$capture(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		MotionBlur.capture();
	}
}
