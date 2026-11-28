package com.extraabilities.client.optimize;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.config.ClientConfig;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;

public final class MotionBlur {
	private static final Identifier[] IDS = {ExtraAbilities.id("dynamic/blur_a"), ExtraAbilities.id("dynamic/blur_b")};
	private static final DynamicTexture[] TEXTURES = new DynamicTexture[2];
	private static int readIndex;
	private static int writeIndex = 1;
	private static boolean ready;
	private static boolean captured;
	private static boolean primed;
	private static float lastYaw;
	private static float lastPitch;
	private static Vec3 lastPosition = Vec3.ZERO;
	private static boolean hasCamera;

	private MotionBlur() {
	}

	public static void capture() {
		captured = false;
		Minecraft minecraft = Minecraft.getInstance();
		ClientConfig config = ConfigStore.get();
		if (!config.motionBlur || config.motionBlurIntensity <= 0 || minecraft.level == null || minecraft.screen != null) {
			ready = false;
			primed = false;
			hasCamera = false;
			return;
		}
		RenderTarget target = minecraft.getMainRenderTarget();
		GpuTexture source = target.getColorTexture();
		if (source == null || (source.usage() & 2) == 0) {
			return;
		}
		ensure(target.width, target.height);
		DynamicTexture destination = TEXTURES[writeIndex];
		if (destination == null || destination.getTexture() == null) {
			return;
		}
		try {
			RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(source, destination.getTexture(), 0, 0, 0, 0, 0, target.width, target.height);
			captured = true;
			ready = true;
		} catch (RuntimeException exception) {
			captured = false;
			ready = false;
		}
	}

	public static void draw(GuiGraphics graphics) {
		if (!captured) {
			return;
		}
		int displayed = readIndex;
		swap();
		if (!primed) {
			primed = true;
			alpha();
			return;
		}
		float alpha = alpha();
		if (alpha < 0.03F) {
			return;
		}
		DynamicTexture texture = TEXTURES[displayed];
		if (texture == null || texture.getTexture() == null) {
			return;
		}
		int color = (Math.round(alpha * 255.0F) << 24) | 0x00FFFFFF;
		int texW = texture.getPixels() == null ? texture.getTexture().getWidth(0) : texture.getPixels().getWidth();
		int texH = texture.getPixels() == null ? texture.getTexture().getHeight(0) : texture.getPixels().getHeight();
		graphics.blit(RenderPipelines.GUI_TEXTURED, IDS[displayed], 0, 0, 0.0F, 0.0F, graphics.guiWidth(), graphics.guiHeight(), texW, texH, texW, texH, color);
	}

	private static float alpha() {
		Minecraft minecraft = Minecraft.getInstance();
		var camera = minecraft.gameRenderer.getMainCamera();
		float yaw = camera.yRot();
		float pitch = camera.xRot();
		Vec3 position = camera.position();
		float motion = 0.0F;
		if (hasCamera) {
			motion = Math.abs(yaw - lastYaw) * 0.035F + Math.abs(pitch - lastPitch) * 0.035F + (float) position.distanceTo(lastPosition) * 0.65F;
		}
		lastYaw = yaw;
		lastPitch = pitch;
		lastPosition = position;
		hasCamera = true;
		float intensity = ConfigStore.get().motionBlurIntensity / 100.0F;
		return Math.min(0.62F, motion * intensity);
	}

	private static void swap() {
		int previous = readIndex;
		readIndex = writeIndex;
		writeIndex = previous;
	}

	private static void ensure(int width, int height) {
		if (TEXTURES[0] != null && TEXTURES[0].getPixels() != null && TEXTURES[0].getPixels().getWidth() == width && TEXTURES[0].getPixels().getHeight() == height) {
			return;
		}
		Minecraft minecraft = Minecraft.getInstance();
		for (int i = 0; i < 2; i++) {
			DynamicTexture texture = new DynamicTexture("ExtraAbilities blur " + i, width, height, false);
			TEXTURES[i] = texture;
			minecraft.getTextureManager().register(IDS[i], texture);
		}
		ready = false;
		primed = false;
		hasCamera = false;
	}
}
