package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.config.ClientConfig;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

@Mixin(Gui.class)
public class GuiExtrasMixin {
	@Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
	private void extraabilities$hideScoreboard(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (ConfigStore.get().hideScoreboard) {
			ci.cancel();
		}
	}

	@Inject(method = "renderBossOverlay", at = @At("HEAD"), cancellable = true)
	private void extraabilities$hideBoss(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (ConfigStore.get().hideBossBar) {
			ci.cancel();
		}
	}

	@Inject(method = "renderTitle", at = @At("HEAD"), cancellable = true)
	private void extraabilities$hideTitles(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (ConfigStore.get().hideTitles) {
			ci.cancel();
		}
	}

	@Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
	private void extraabilities$hideEffects(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
		if (ConfigStore.get().hideEffectIcons) {
			ci.cancel();
		}
	}

	@Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
	private void extraabilities$hidePortal(GuiGraphics graphics, float alpha, CallbackInfo ci) {
		if (ConfigStore.get().hidePortal) {
			ci.cancel();
		}
	}

	@Inject(method = "renderTextureOverlay", at = @At("HEAD"), cancellable = true)
	private void extraabilities$hideOverlays(GuiGraphics graphics, Identifier texture, float alpha, CallbackInfo ci) {
		ClientConfig config = ConfigStore.get();
		String path = texture.getPath();
		if (config.hidePumpkin && path.contains("pumpkin")) {
			ci.cancel();
		} else if (config.hideSnowOverlay && path.contains("powder_snow")) {
			ci.cancel();
		}
	}
}
