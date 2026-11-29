package com.extraabilities.client.features;

import java.lang.management.ManagementFactory;
import java.util.Locale;

import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.config.ClientConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;

public final class ExtraHud {
	private ExtraHud() {
	}

	public static void render(GuiGraphics graphics, net.minecraft.client.DeltaTracker deltaTracker) {
		Minecraft minecraft = Minecraft.getInstance();
		ClientConfig config = ConfigStore.get();
		if (!config.hudEnabled || minecraft.options.hideGui || minecraft.player == null || minecraft.level == null) {
			return;
		}
		Font font = minecraft.font;
		int x = 4;
		int y = 4;
		int color = 0xFFE8E8E8;
		LocalPlayer player = minecraft.player;
		if (config.hudFps) {
			y = line(graphics, font, x, y, "FPS " + minecraft.getFps(), color);
		}
		if (config.hudPing) {
			int ping = ExtraFeatures.ping(minecraft);
			y = line(graphics, font, x, y, ping < 0 ? "Ping --" : "Ping " + ping + "ms", color);
		}
		if (config.hudCoords) {
			y = line(graphics, font, x, y, String.format(Locale.ROOT, "XYZ %.1f %.1f %.1f", player.getX(), player.getY(), player.getZ()), color);
		}
		if (config.hudDirection) {
			y = line(graphics, font, x, y, "Facing " + ExtraFeatures.direction(player.getYRot()), color);
		}
		if (config.hudSpeed) {
			double speed = player.getDeltaMovement().horizontalDistance() * 20.0;
			y = line(graphics, font, x, y, String.format(Locale.ROOT, "Speed %.2f", speed), color);
		}
		if (config.hudBiome) {
			Holder<Biome> biome = minecraft.level.getBiome(player.blockPosition());
			y = line(graphics, font, x, y, "Biome " + biome.getRegisteredName(), color);
		}
		if (config.hudLight) {
			BlockPos pos = player.blockPosition();
			int block = minecraft.level.getBrightness(LightLayer.BLOCK, pos);
			int sky = minecraft.level.getBrightness(LightLayer.SKY, pos);
			y = line(graphics, font, x, y, "Light b" + block + " s" + sky, color);
		}
		if (config.hudCps) {
			y = line(graphics, font, x, y, "CPS " + ExtraFeatures.cps(), color);
		}
		if (config.hudKeystrokes) {
			y = line(graphics, font, x, y, keys(minecraft), color);
		}
		if (config.hudHunger) {
			y = line(graphics, font, x, y, "HP " + String.format(Locale.ROOT, "%.1f", player.getHealth()) + " Food " + player.getFoodData().getFoodLevel() + " Sat " + String.format(Locale.ROOT, "%.1f", player.getFoodData().getSaturationLevel()), color);
		}
		if (config.hudArmor) {
			y = line(graphics, font, x, y, armor(player), color);
		}
		if (config.hudPotions) {
			StringBuilder effects = new StringBuilder("Fx");
			for (MobEffectInstance effect : player.getActiveEffects()) {
				effects.append(' ').append(effect.getDescriptionId().replace("effect.minecraft.", "")).append(effect.getAmplifier() + 1);
			}
			if (effects.length() == 2) {
				effects.append(" none");
			}
			y = line(graphics, font, x, y, effects.toString(), color);
		}
		if (config.hudTarget) {
			y = line(graphics, font, x, y, "Look " + ExtraFeatures.lookingAt(minecraft), color);
		}
		if (config.hudServer) {
			String ip = minecraft.getCurrentServer() == null ? "local" : minecraft.getCurrentServer().ip;
			y = line(graphics, font, x, y, "Server " + ip, color);
		}
		if (config.hudMemory || config.showPerformance) {
			Runtime runtime = Runtime.getRuntime();
			long used = (runtime.totalMemory() - runtime.freeMemory()) / 1024 / 1024;
			long max = runtime.maxMemory() / 1024 / 1024;
			double cpu = ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean os ? os.getProcessCpuLoad() * 100.0 : -1.0;
			String memory = "RAM " + used + "/" + max + "MB";
			if (cpu >= 0) {
				memory += String.format(Locale.ROOT, " CPU %.0f%%", cpu);
			}
			line(graphics, font, x, y, memory, color);
		}
	}

	private static String keys(Minecraft minecraft) {
		return (minecraft.options.keyUp.isDown() ? "W" : "_")
			+ (minecraft.options.keyLeft.isDown() ? "A" : "_")
			+ (minecraft.options.keyDown.isDown() ? "S" : "_")
			+ (minecraft.options.keyRight.isDown() ? "D" : "_")
			+ (minecraft.options.keyJump.isDown() ? "J" : "_")
			+ (minecraft.options.keyAttack.isDown() ? "L" : "_")
			+ (minecraft.options.keyUse.isDown() ? "R" : "_");
	}

	private static String armor(LocalPlayer player) {
		StringBuilder text = new StringBuilder("Armor " + player.getArmorValue());
		for (EquipmentSlot slot : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
			ItemStack stack = player.getItemBySlot(slot);
			if (!stack.isEmpty() && stack.isDamageableItem()) {
				int left = stack.getMaxDamage() - stack.getDamageValue();
				text.append(' ').append(left);
			}
		}
		return text.toString();
	}

	private static int line(GuiGraphics graphics, Font font, int x, int y, String text, int color) {
		graphics.drawString(font, text, x, y, color, true);
		return y + font.lineHeight + 1;
	}
}
