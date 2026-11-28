package com.extraabilities.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.client.optimize.ModCompatibility;
import com.extraabilities.client.optimize.OptimizationApplier;
import com.extraabilities.client.ui.EaText;
import com.extraabilities.client.ui.NotificationManager;
import com.extraabilities.client.ui.UiDraw;
import com.extraabilities.client.ui.UiTheme;
import com.extraabilities.client.ui.widget.EaButton;
import com.extraabilities.client.ui.widget.EaSlider;
import com.extraabilities.client.ui.widget.EaToggle;
import com.extraabilities.config.ClientConfig;
import com.extraabilities.config.Presets;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public final class EaOptimizationScreen extends EaScreen {
	private enum Category {
		OVERVIEW("Overview"),
		FPS("FPS"),
		RENDERING("Rendering"),
		MEMORY("Memory"),
		GPU("GPU"),
		CPU("CPU"),
		NETWORK("Network"),
		VISUAL("Visual"),
		BLUR("Motion Blur");

		final String label;

		Category(String label) {
			this.label = label;
		}
	}

	private final Screen parent;
	private Category category = Category.OVERVIEW;
	private final List<AbstractWidget> controls = new ArrayList<>();
	private final List<String> labels = new ArrayList<>();
	private int scroll;

	public EaOptimizationScreen(Screen parent) {
		super(Component.literal("Optimization"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		controls.clear();
		labels.clear();
		int y = 58;
		for (Category value : Category.values()) {
			Category selected = value;
			EaButton button = new EaButton(16, y, 132, 20, value.label, () -> {
				category = selected;
				scroll = 0;
				rebuild();
			});
			addRenderableWidget(button);
			y += 24;
		}
		addRenderableWidget(new EaButton(16, height - 32, 132, 22, "BACK", this::onClose));
		rebuild();
	}

	private void rebuild() {
		for (AbstractWidget widget : controls) {
			removeWidget(widget);
		}
		controls.clear();
		labels.clear();
		ClientConfig config = ConfigStore.get();
		switch (category) {
			case OVERVIEW -> overview(config);
			case FPS -> fps(config);
			case RENDERING -> rendering(config);
			case MEMORY -> memory(config);
			case GPU -> gpu(config);
			case CPU -> cpu(config);
			case NETWORK -> network(config);
			case VISUAL -> visual(config);
			case BLUR -> blur(config);
		}
		layout();
	}

	private void overview(ClientConfig config) {
		preset("LOW-END PC", "LOW_END");
		preset("BALANCED", "BALANCED");
		preset("HIGH FPS", "HIGH_FPS");
		preset("EXTREME FPS", "EXTREME");
		note("Profile  " + config.profile.replace('_', ' '));
		note("Render distance " + config.renderDistance + "   particles " + config.particles.toLowerCase(Locale.ROOT));
		note("FPS shown in game is Minecraft's own counter.");
		for (String mod : ModCompatibility.OPTIONAL) {
			note(mod + (ModCompatibility.loaded(mod) ? "   detected" : "   not installed"));
		}
	}

	private void fps(ClientConfig config) {
		preset("LOW-END PC", "LOW_END");
		preset("BALANCED", "BALANCED");
		preset("HIGH FPS", "HIGH_FPS");
		preset("EXTREME FPS", "EXTREME");
		toggle("Optimized rendering", config.optimizedRendering, value -> {
			config.optimizedRendering = value;
			config.ambientOcclusion = !value;
			config.cutoutLeaves = !value;
			config.improvedTransparency = false;
			commit(true);
		});
		toggle("Entity rendering optimization", config.entityRendering, value -> {
			config.entityRendering = value;
			if (!value) {
				config.entityCullDistance = 0;
			} else if (config.entityCullDistance == 0) {
				config.entityCullDistance = 64;
			}
			commit(true);
		});
		slider("Entity cull distance", config.entityCullDistance, 0, 128, value -> {
			config.entityCullDistance = (int) Math.round(value);
			config.entityRendering = config.entityCullDistance > 0;
		});
		toggle("Chunk rendering optimization", config.chunkRendering, value -> {
			config.chunkRendering = value;
			config.prioritizeNearby = value;
			if (value && config.renderDistance > 12) {
				config.renderDistance = 8;
			}
			commit(true);
		});
		slider("Render distance", config.renderDistance, 2, 16, value -> config.renderDistance = (int) Math.round(value));
		toggle("Particle optimization", config.particleOptimization, value -> {
			config.particleOptimization = value;
			config.particles = value ? "DECREASED" : "ALL";
			commit(true);
		});
		slider("Particles per tick", config.particleBudget, 8, 400, value -> config.particleBudget = (int) Math.round(value));
		toggle("Animation optimization", config.animationOptimization, value -> {
			config.animationOptimization = value;
			config.animationStride = value ? Math.max(2, config.animationStride) : 1;
			commit(true);
		});
		slider("Animation stride", config.animationStride, 1, 4, value -> config.animationStride = (int) Math.round(value));
	}

	private void rendering(ClientConfig config) {
		slider("Render distance", config.renderDistance, 2, 16, value -> config.renderDistance = (int) Math.round(value));
		slider("Entity distance", config.entityDistance, 0.5, 2.0, value -> config.entityDistance = Math.round(value * 4.0) / 4.0);
		toggle("Ambient occlusion", config.ambientOcclusion, value -> {
			config.ambientOcclusion = value;
			config.optimizedRendering = !value && !config.cutoutLeaves;
			commit(true);
		});
		toggle("Cutout leaves", config.cutoutLeaves, value -> {
			config.cutoutLeaves = value;
			commit(true);
		});
		toggle("Chunk builder priority", config.prioritizeNearby, value -> {
			config.prioritizeNearby = value;
			commit(true);
		});
		note(config.prioritizeNearby ? "Chunk updates: nearby" : "Chunk updates: player affected");
	}

	private void memory(ClientConfig config) {
		toggle("Memory optimization", config.memoryOptimization, value -> {
			config.memoryOptimization = value;
			if (value) {
				config.mipmapLevels = Math.min(config.mipmapLevels, 2);
				config.biomeBlend = Math.min(config.biomeBlend, 2);
			}
			commit(true);
		});
		slider("Mipmap level", config.mipmapLevels, 0, 4, value -> config.mipmapLevels = (int) Math.round(value));
		slider("Biome blend", config.biomeBlend, 0, 7, value -> config.biomeBlend = (int) Math.round(value));
		slider("Entity distance scale", config.entityDistance, 0.5, 2.0, value -> config.entityDistance = Math.round(value * 4.0) / 4.0);
		note("Lower mipmaps and biome blend reduce texture and color memory.");
	}

	private void gpu(ClientConfig config) {
		toggle("GPU optimization", config.gpuOptimization, value -> {
			config.gpuOptimization = value;
			config.vsync = !value;
			config.fastFiltering = value;
			config.shadows = !value && config.shadows;
			if (value) {
				config.shadows = false;
				config.anisotropy = 1;
			}
			commit(true);
		});
		toggle("VSync", config.vsync, value -> {
			config.vsync = value;
			commit(true);
		});
		toggle("Entity shadows", config.shadows, value -> {
			config.shadows = value;
			commit(true);
		});
		slider("Max FPS  (260 = unlimited)", config.maxFps, 30, 260, value -> config.maxFps = (int) Math.round(value));
		slider("Anisotropic filtering", config.anisotropy, 1, 3, value -> config.anisotropy = (int) Math.round(value));
		note(config.fastFiltering ? "Texture filtering: none" : "Texture filtering: RGSS");
	}

	private void cpu(ClientConfig config) {
		toggle("CPU optimization", config.cpuOptimization, value -> {
			config.cpuOptimization = value;
			if (value) {
				config.simulationDistance = Math.min(config.simulationDistance, 8);
				config.prioritizeNearby = true;
			}
			commit(true);
		});
		slider("Simulation distance", config.simulationDistance, 5, 16, value -> config.simulationDistance = (int) Math.round(value));
		toggle("Reduce background work", config.reducedBackground, value -> {
			config.reducedBackground = value;
			commit(true);
		});
		note("Background work caps FPS while the window is minimized.");
	}

	private void network(ClientConfig config) {
		toggle("Network optimization", config.networkOptimization, value -> {
			config.networkOptimization = value;
			commit(true);
		});
		slider("Weather radius", config.weatherRadius, 3, 10, value -> config.weatherRadius = (int) Math.round(value));
		note(config.networkOptimization ? "Server list refresh: 12 seconds" : "Server list refresh: 7 seconds");
		note("Particle budget also drops excess particles created by the network.");
	}

	private void visual(ClientConfig config) {
		slider("Menu blur", config.menuBlur, 0, 8, value -> config.menuBlur = (int) Math.round(value));
		toggle("Vignette", config.vignette, value -> {
			config.vignette = value;
			commit(true);
		});
		slider("Cloud range", config.cloudRange, 16, 128, value -> config.cloudRange = (int) Math.round(value));
		note("Clouds: " + config.clouds);
		cycleClouds(config);
	}

	private void blur(ClientConfig config) {
		toggle("Motion blur", config.motionBlur, value -> {
			config.motionBlur = value;
			commit(true);
		});
		slider("Intensity", config.motionBlurIntensity, 0, 100, value -> config.motionBlurIntensity = (int) Math.round(value));
		note("Blends the previous frame while the camera is moving.");
		note("Standing still skips the blend. F7 toggles it in game.");
	}

	private void preset(String label, String name) {
		EaButton button = new EaButton(0, 0, 180, 22, label, () -> {
			Presets.apply(ConfigStore.get(), name);
			OptimizationApplier.apply();
			ConfigStore.save();
			NotificationManager.push(label + " applied");
			minecraft.execute(this::rebuildIfOpen);
		});
		controls.add(button);
		labels.add("");
		addRenderableWidget(button);
	}

	private void toggle(String label, boolean value, java.util.function.Consumer<Boolean> listener) {
		EaToggle toggle = new EaToggle(0, 0, value, listener);
		controls.add(toggle);
		labels.add(label);
		addRenderableWidget(toggle);
	}

	private void slider(String label, double value, double min, double max, java.util.function.DoubleConsumer listener) {
		EaSlider slider = new EaSlider(0, 0, 280, min, max, value, next -> {
			listener.accept(next);
			ConfigStore.get().profile = "CUSTOM";
			OptimizationApplier.apply(false);
		}, () -> {
			OptimizationApplier.apply(true);
			ConfigStore.save();
		}, current -> label + "   " + format(current));
		controls.add(slider);
		labels.add("");
		addRenderableWidget(slider);
	}

	private void note(String text) {
		labels.add("#" + text);
		controls.add(null);
	}

	private void cycleClouds(ClientConfig config) {
		EaButton button = new EaButton(0, 0, 180, 22, "Clouds: " + config.clouds, () -> {
			config.clouds = switch (config.clouds) {
				case "OFF" -> "FAST";
				case "FAST" -> "FANCY";
				default -> "OFF";
			};
			commit(true);
			minecraft.execute(this::rebuildIfOpen);
		});
		controls.add(button);
		labels.add("");
		addRenderableWidget(button);
	}

	private void rebuildIfOpen() {
		if (minecraft.screen == this) {
			rebuild();
		}
	}

	private void commit(boolean save) {
		ConfigStore.get().profile = "CUSTOM";
		OptimizationApplier.apply(save);
		if (save) {
			ConfigStore.save();
		}
	}

	private void layout() {
		int x = 168;
		int y = 64 - scroll;
		int contentWidth = Math.max(220, width - 196);
		for (int i = 0; i < controls.size(); i++) {
			AbstractWidget widget = controls.get(i);
			String label = labels.get(i);
			if (widget == null) {
				y += 18;
				continue;
			}
			if (widget instanceof EaSlider) {
				widget.setX(x);
				widget.setY(y + 12);
				widget.setWidth(contentWidth);
				y += 36;
			} else if (widget instanceof EaToggle) {
				widget.setX(x + contentWidth - 48);
				widget.setY(y);
				y += 28;
			} else {
				widget.setX(x);
				widget.setY(y);
				widget.setWidth(Math.min(220, contentWidth));
				y += 28;
			}
			widget.visible = widget.getY() > 48 && widget.getY() < height - 16;
			if (label.startsWith("#")) {
				y += 4;
			}
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		layout();
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawString(font, EaText.of("OPTIMIZATION"), 168, 22, UiTheme.TEXT, false);
		graphics.drawString(font, "Changes are applied to Minecraft's video settings.", 168, 38, UiTheme.MUTED, false);
		int y = 64 - scroll;
		int x = 168;
		for (int i = 0; i < controls.size(); i++) {
			AbstractWidget widget = controls.get(i);
			String label = labels.get(i);
			if (widget == null) {
				if (y > 50 && y < height - 12) {
					graphics.drawString(font, label.substring(1), x, y, UiTheme.MUTED, false);
				}
				y += 18;
				continue;
			}
			if (widget instanceof EaToggle && y > 50 && y < height - 12) {
				graphics.drawString(font, label, x, widget.getY() + 6, UiTheme.TEXT, false);
			}
			if (widget instanceof EaSlider) {
				y += 36;
			} else if (widget instanceof EaToggle || widget instanceof EaButton) {
				y += 28;
			}
		}
		drawNotices(graphics);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		scroll = Math.max(0, scroll - (int) Math.signum(scrollY) * 28);
		return true;
	}

	@Override
	public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		if (minecraft.level == null) {
			super.renderBackground(graphics, mouseX, mouseY, partialTick);
		} else {
			graphics.fill(0, 0, width, height, 0xF00C0E0D);
		}
		UiDraw.panel(graphics, 8, 8, 148, height - 16, UiTheme.PANEL);
	}

	@Override
	public void onClose() {
		if (parent == null) {
			minecraft.setScreen(null);
			if (minecraft.player != null) {
				minecraft.mouseHandler.grabMouse();
			}
		} else {
			minecraft.setScreen(parent);
		}
	}

	private static String format(double value) {
		if (Math.abs(value - Math.rint(value)) < 0.01) {
			return Integer.toString((int) Math.rint(value));
		}
		return String.format(Locale.ROOT, "%.2f", value);
	}
}
