package com.extraabilities.client.optimize;

import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.config.ClientConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class OptimizationRuntime {
	private static int particlesThisTick;

	private OptimizationRuntime() {
	}

	public static void resetParticles() {
		particlesThisTick = 0;
	}

	public static boolean dropParticle() {
		ClientConfig config = ConfigStore.get();
		if (!config.particleOptimization) {
			return false;
		}
		particlesThisTick++;
		return particlesThisTick > Math.max(1, config.particleBudget);
	}

	public static int animationStride() {
		ClientConfig config = ConfigStore.get();
		if (!config.animationOptimization) {
			return 1;
		}
		return Math.max(1, config.animationStride);
	}

	public static boolean cullEntity(Entity entity) {
		if (ModCompatibility.loaded("entityculling")) {
			return false;
		}
		ClientConfig config = ConfigStore.get();
		if (!config.entityRendering || config.entityCullDistance <= 0 || entity instanceof Player) {
			return false;
		}
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft.player != null && (entity == minecraft.player.getVehicle() || entity.hasPassenger(minecraft.player))) {
			return false;
		}
		Vec3 camera = minecraft.gameRenderer.getMainCamera().position();
		double reach = config.entityCullDistance;
		return entity.distanceToSqr(camera) > reach * reach;
	}

	public static boolean cullBlockEntity(Vec3 center) {
		if (ModCompatibility.loaded("enhancedblockentities") || ModCompatibility.loaded("moreculling")) {
			return false;
		}
		ClientConfig config = ConfigStore.get();
		if (!config.entityRendering || config.entityCullDistance <= 0) {
			return false;
		}
		Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().position();
		double reach = Math.max(16.0, config.entityCullDistance * 0.85);
		return center.distanceToSqr(camera) > reach * reach;
	}
}
