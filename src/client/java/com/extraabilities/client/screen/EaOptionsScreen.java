package com.extraabilities.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.extraabilities.client.resource.ForcedPackManager;
import com.extraabilities.client.ui.EaText;
import com.extraabilities.client.ui.UiDraw;
import com.extraabilities.client.ui.UiTheme;
import com.extraabilities.client.ui.widget.EaButton;
import com.extraabilities.client.ui.widget.EaSlider;
import com.extraabilities.client.ui.widget.EaToggle;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.controls.ControlsScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;

public final class EaOptionsScreen extends EaScreen {
	private enum Page {
		VIDEO("Video"),
		AUDIO("Audio"),
		CONTROLS("Controls"),
		ACCESS("Accessibility"),
		CHAT("Chat");

		final String label;

		Page(String label) {
			this.label = label;
		}
	}

	private final Screen parent;
	private Page page = Page.VIDEO;
	private final List<AbstractWidget> controls = new ArrayList<>();
	private final List<String> labels = new ArrayList<>();
	private int scroll;

	public EaOptionsScreen(Screen parent) {
		super(Component.literal("Options"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int y = 58;
		for (Page value : Page.values()) {
			Page selected = value;
			addRenderableWidget(new EaButton(16, y, 132, 20, value.label, () -> {
				page = selected;
				scroll = 0;
				rebuild();
			}));
			y += 24;
		}
		addRenderableWidget(new EaButton(16, height - 32, 132, 22, "BACK", this::onClose));
		rebuild();
	}

	private void rebuild() {
		for (AbstractWidget widget : controls) {
			if (widget != null) {
				removeWidget(widget);
			}
		}
		controls.clear();
		labels.clear();
		switch (page) {
			case VIDEO -> video();
			case AUDIO -> audio();
			case CONTROLS -> controlsPage();
			case ACCESS -> access();
			case CHAT -> chat();
		}
	}

	private void video() {
		intOption("Field of view", minecraft.options.fov(), 30, 110);
		doubleOption("Brightness", minecraft.options.gamma(), 0, 1);
		intOption("GUI scale", minecraft.options.guiScale(), 0, 4);
		boolOption("Fullscreen", minecraft.options.fullscreen());
		cycle("Attack indicator", minecraft.options.attackIndicator());
		cycle("Main hand", minecraft.options.mainHand());
		note("Render distance, FPS limit, particles and clouds are in Optimization.");
		button("Open optimization", () -> minecraft.setScreen(new EaOptimizationScreen(this)));
	}

	private void audio() {
		for (SoundSource source : SoundSource.values()) {
			String name = source.getName();
			doubleOption(name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1), minecraft.options.getSoundSourceOptionInstance(source), 0, 1);
		}
	}

	private void controlsPage() {
		button("Keybinds", () -> minecraft.setScreen(new ControlsScreen(this, minecraft.options)));
		doubleOption("Sensitivity", minecraft.options.sensitivity(), 0, 1);
		boolOption("Invert X", minecraft.options.invertMouseX());
		boolOption("Invert Y", minecraft.options.invertMouseY());
		boolOption("Raw mouse input", minecraft.options.rawMouseInput());
		boolOption("Discrete scrolling", minecraft.options.discreteMouseScroll());
		double wheel = minecraft.options.mouseWheelSensitivity().get();
		slider("Scroll sensitivity", Math.max(0.05, Math.min(5.0, wheel)), 0.05, 5.0, value -> minecraft.options.mouseWheelSensitivity().set(value), value -> "Scroll sensitivity   " + String.format(Locale.ROOT, "%.2f", value));
	}

	private void access() {
		cycle("Narrator", minecraft.options.narrator());
		boolOption("Auto jump", minecraft.options.autoJump());
		boolOption("Toggle crouch", minecraft.options.toggleCrouch());
		boolOption("Toggle sprint", minecraft.options.toggleSprint());
		doubleOption("Distortion effects", minecraft.options.screenEffectScale(), 0, 1);
		doubleOption("FOV effects", minecraft.options.fovEffectScale(), 0, 1);
		doubleOption("Darkness pulsing", minecraft.options.darknessEffectScale(), 0, 1);
		doubleOption("Damage tilt", minecraft.options.damageTiltStrength(), 0, 1);
		boolOption("Hide lightning flashes", minecraft.options.hideLightningFlash());
		boolOption("High contrast", minecraft.options.highContrast(), ForcedPackManager::enforceSelection);
		boolOption("High contrast outline", minecraft.options.highContrastBlockOutline());
		boolOption("Show subtitles", minecraft.options.showSubtitles());
		boolOption("View bobbing", minecraft.options.bobView());
		boolOption("Force Unicode font", minecraft.options.forceUnicodeFont());
		button("Language", () -> minecraft.setScreen(new LanguageSelectScreen(this, minecraft.options, minecraft.getLanguageManager())));
	}

	private void chat() {
		doubleOption("Chat opacity", minecraft.options.chatOpacity(), 0, 1);
		doubleOption("Chat scale", minecraft.options.chatScale(), 0, 1);
		doubleOption("Chat width", minecraft.options.chatWidth(), 0, 1);
		doubleOption("Line spacing", minecraft.options.chatLineSpacing(), 0, 1);
		doubleOption("Chat delay", minecraft.options.chatDelay(), 0, 1);
		doubleOption("Text background", minecraft.options.textBackgroundOpacity(), 0, 1);
		boolOption("Background for chat only", minecraft.options.backgroundForChatOnly());
		cycle("Chat visibility", minecraft.options.chatVisibility());
	}

	private void intOption(String label, OptionInstance<Integer> option, int min, int max) {
		slider(label, option.get(), min, max, value -> option.set((int) Math.round(value)), current -> label + "   " + (int) Math.round(current));
	}

	private void doubleOption(String label, OptionInstance<Double> option, double min, double max) {
		double current = Math.max(min, Math.min(max, option.get()));
		slider(label, current, min, max, value -> option.set(value), value -> label + "   " + (int) Math.round(value * 100.0) + "%");
	}

	private void boolOption(String label, OptionInstance<Boolean> option) {
		boolOption(label, option, () -> {
		});
	}

	private void boolOption(String label, OptionInstance<Boolean> option, Runnable after) {
		EaToggle toggle = new EaToggle(0, 0, Boolean.TRUE.equals(option.get()), value -> {
			option.set(value);
			after.run();
			minecraft.options.save();
		});
		add(toggle, label);
	}

	private void cycle(String label, OptionInstance<?> option) {
		EaButton button = new EaButton(0, 0, 220, 22, cycleLabel(label, option), () -> {
			cycleValue(option);
			minecraft.options.save();
			minecraft.execute(this::rebuildIfOpen);
		});
		add(button, "");
	}

	private void button(String label, Runnable action) {
		add(new EaButton(0, 0, 220, 22, label, action), "");
	}

	private void rebuildIfOpen() {
		if (minecraft.screen == this) {
			rebuild();
		}
	}

	private void note(String text) {
		labels.add("#" + text);
		controls.add(null);
	}

	private void slider(String label, double value, double min, double max, java.util.function.DoubleConsumer listener, java.util.function.DoubleFunction<String> formatter) {
		EaSlider slider = new EaSlider(0, 0, 280, min, max, value, listener, () -> minecraft.options.save(), formatter);
		add(slider, "");
	}

	private void add(AbstractWidget widget, String label) {
		controls.add(widget);
		labels.add(label);
		addRenderableWidget(widget);
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void cycleValue(OptionInstance option) {
		Object current = option.get();
		if (current instanceof Enum<?> value) {
			Object[] constants = value.getDeclaringClass().getEnumConstants();
			option.set(constants[(value.ordinal() + 1) % constants.length]);
		}
	}

	private static String cycleLabel(String label, OptionInstance<?> option) {
		Object value = option.get();
		String name = value instanceof Enum<?> enumeration ? enumeration.name().toLowerCase(Locale.ROOT).replace('_', ' ') : String.valueOf(value);
		return label + ": " + name;
	}

	private void layout() {
		int x = 168;
		int y = 64 - scroll;
		int contentWidth = Math.max(220, width - 196);
		for (int i = 0; i < controls.size(); i++) {
			AbstractWidget widget = controls.get(i);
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
				widget.setWidth(Math.min(260, contentWidth));
				y += 28;
			}
			widget.visible = widget.getY() > 48 && widget.getY() < height - 12;
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		layout();
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawString(font, EaText.of("OPTIONS"), 168, 22, UiTheme.TEXT, false);
		graphics.drawString(font, "Resource packs are managed by ExtraAbilities.", 168, 38, UiTheme.MUTED, false);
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
			} else if (widget instanceof EaToggle && widget.visible) {
				graphics.drawString(font, label, x, widget.getY() + 6, UiTheme.TEXT, false);
				y += 28;
			} else if (widget instanceof EaSlider) {
				y += 36;
			} else {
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
		minecraft.options.save();
		minecraft.setScreen(parent);
	}
}
