package com.extraabilities.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.extraabilities.client.ui.UiTheme;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Overlay;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.util.Mth;

@Mixin(LoadingOverlay.class)
public class LoadingOverlayMixin {
	@Shadow
	private Minecraft minecraft;
	@Shadow
	private ReloadInstance reload;
	@Shadow
	private float currentProgress;
	@Shadow
	private long fadeOutStart;
	@Shadow
	private long fadeInStart;
	@Shadow
	private boolean fadeIn;

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void extraabilities$render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		ci.cancel();
		int width = graphics.guiWidth();
		int height = graphics.guiHeight();
		long now = Util.getMillis();
		if (this.fadeIn && this.fadeInStart == -1L) {
			this.fadeInStart = now;
		}
		float fadeOut = this.fadeOutStart > -1L ? (now - this.fadeOutStart) / 1000.0F : -1.0F;
		float fadeInAnim = this.fadeInStart > -1L ? (now - this.fadeInStart) / 500.0F : -1.0F;
		int alpha = 255;
		if (fadeOut >= 1.0F) {
			if (this.minecraft.screen != null) {
				this.minecraft.screen.renderWithTooltipAndSubtitles(graphics, 0, 0, partialTick);
			}
			graphics.nextStratum();
			alpha = Mth.ceil((1.0F - Mth.clamp(fadeOut - 1.0F, 0.0F, 1.0F)) * 255.0F);
		} else if (this.fadeIn) {
			if (this.minecraft.screen != null && fadeInAnim < 1.0F) {
				this.minecraft.screen.renderWithTooltipAndSubtitles(graphics, mouseX, mouseY, partialTick);
			}
			graphics.nextStratum();
			alpha = Mth.ceil(Mth.clamp((double) fadeInAnim, 0.15, 1.0) * 255.0);
		} else {
			RenderSystem.getDevice().createCommandEncoder().clearColorTexture(this.minecraft.getMainRenderTarget().getColorTexture(), 0xFF0C0E0D);
		}
		graphics.fill(0, 0, width, height, (alpha << 24) | 0x0C0E0D);
		int barWidth = Math.min(280, width - 80);
		int x = width / 2 - barWidth / 2;
		int y = (int) (height * 0.62F);
		float actual = this.reload.getActualProgress();
		this.currentProgress = Mth.clamp(this.currentProgress * 0.95F + actual * 0.05F, 0.0F, 1.0F);
		graphics.drawCenteredString(this.minecraft.font, "EXTRAABILITIES", width / 2, y - 36, UiTheme.TEXT);
		graphics.fill(x, y, x + barWidth, y + 3, 0xFF242826);
		graphics.fill(x, y, x + Math.round(barWidth * this.currentProgress), y + 3, UiTheme.ACCENT);
		if (fadeOut >= 2.0F) {
			this.minecraft.setOverlay((Overlay) null);
		}
	}
}
