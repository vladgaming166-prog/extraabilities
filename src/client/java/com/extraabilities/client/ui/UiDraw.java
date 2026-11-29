package com.extraabilities.client.ui;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.resource.BackgroundManager;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;

public final class UiDraw {
	private static final Identifier PANEL = ExtraAbilities.id("textures/gui/panel.png");

	private UiDraw() {
	}

	public static void panel(GuiGraphics graphics, int x, int y, int width, int height, int color) {
		if (width < 16 || height < 16) {
			graphics.fill(x, y, x + width, y + height, color);
			return;
		}
		int corner = 8;
		blit(graphics, x, y, 0, 0, corner, corner, corner, corner, color);
		blit(graphics, x + width - corner, y, 24, 0, corner, corner, corner, corner, color);
		blit(graphics, x, y + height - corner, 0, 24, corner, corner, corner, corner, color);
		blit(graphics, x + width - corner, y + height - corner, 24, 24, corner, corner, corner, corner, color);
		blit(graphics, x + corner, y, 8, 0, width - 16, corner, 16, corner, color);
		blit(graphics, x + corner, y + height - corner, 8, 24, width - 16, corner, 16, corner, color);
		blit(graphics, x, y + corner, 0, 8, corner, height - 16, corner, 16, color);
		blit(graphics, x + width - corner, y + corner, 24, 8, corner, height - 16, corner, 16, color);
		blit(graphics, x + corner, y + corner, 8, 8, width - 16, height - 16, 16, 16, color);
	}

	public static void menuBackdrop(GuiGraphics graphics, int width, int height, float ageSeconds) {
		if (BackgroundManager.hasImage()) {
			float zoom = 1.045F + Mth.sin(ageSeconds * 0.15F) * 0.018F;
			int imageWidth = BackgroundManager.width();
			int imageHeight = BackgroundManager.height();
			float cover = Math.max(width / (float) imageWidth, height / (float) imageHeight) * zoom;
			int destW = Math.max(1, Math.round(imageWidth * cover));
			int destH = Math.max(1, Math.round(imageHeight * cover));
			int x = (width - destW) / 2 + Math.round(Mth.sin(ageSeconds * 0.07F) * 8.0F);
			int y = (height - destH) / 2 + Math.round(Mth.cos(ageSeconds * 0.05F) * 6.0F);
			graphics.blit(RenderPipelines.GUI_TEXTURED, BackgroundManager.texture(), x, y, 0.0F, 0.0F, destW, destH, imageWidth, imageHeight, imageWidth, imageHeight, 0xFFFFFFFF);
		} else {
			graphics.fill(0, 0, width, height, UiTheme.BG);
			graphics.fillGradient(0, 0, width, height / 2, 0xFF101412, 0xFF0C0E0D);
			graphics.fillGradient(0, height / 2, width, height, 0xFF0C0E0D, 0xFF080A09);
		}
		graphics.fill(0, 0, width, height, 0x66101010);
		int edge = Math.max(24, height / 7);
		graphics.fillGradient(0, 0, width, edge, 0xC0000000, 0x00000000);
		graphics.fillGradient(0, height - edge, width, height, 0x00000000, 0xD0000000);
	}

	private static void blit(GuiGraphics graphics, int x, int y, int u, int v, int destW, int destH, int srcW, int srcH, int color) {
		graphics.blit(RenderPipelines.GUI_TEXTURED, PANEL, x, y, u, v, destW, destH, srcW, srcH, 32, 32, color);
	}
}
