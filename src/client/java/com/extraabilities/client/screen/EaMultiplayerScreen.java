package com.extraabilities.client.screen;

import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.extraabilities.ExtraAbilities;
import com.extraabilities.client.config.ConfigStore;
import com.extraabilities.client.ui.EaText;
import com.extraabilities.client.ui.UiDraw;
import com.extraabilities.client.ui.UiTheme;
import com.extraabilities.client.ui.widget.EaButton;
import com.extraabilities.servers.FixedServers;
import com.mojang.blaze3d.platform.NativeImage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerStatusPinger;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.EventLoopGroupHolder;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

public final class EaMultiplayerScreen extends EaScreen {
	private static final int CARD_HEIGHT = 64;
	private static final int GAP = 8;
	private final Screen parent;
	private final ServerStatusPinger pinger = new ServerStatusPinger();
	private final List<ServerData> servers = new ArrayList<>();
	private final boolean[] featured;
	private final float[] hover;
	private final Map<String, Identifier> icons = new HashMap<>();
	private final java.util.Set<String> iconsFailed = new java.util.HashSet<>();
	private int scroll;
	private long lastRefresh;

	public EaMultiplayerScreen(Screen parent) {
		super(Component.literal("Multiplayer"));
		this.parent = parent;
		List<FixedServers.Entry> entries = FixedServers.all();
		featured = new boolean[entries.size()];
		hover = new float[entries.size()];
		for (int i = 0; i < entries.size(); i++) {
			FixedServers.Entry entry = entries.get(i);
			ServerData data = new ServerData(entry.name(), entry.address(), ServerData.Type.OTHER);
			data.setResourcePackStatus(ServerData.ServerPackStatus.DISABLED);
			servers.add(data);
			featured[i] = entry.featured();
		}
	}

	@Override
	protected void init() {
		addRenderableWidget(new EaButton(width / 2 - 80, height - 32, 160, 24, "BACK", this::onClose));
		if (lastRefresh == 0L) {
			refresh();
		}
	}

	@Override
	public void tick() {
		pinger.tick();
		long interval = ConfigStore.get().networkOptimization ? 12000L : 7000L;
		if (Util.getMillis() - lastRefresh >= interval) {
			refresh();
		}
	}

	@Override
	public void removed() {
		pinger.removeAll();
	}

	private void refresh() {
		lastRefresh = Util.getMillis();
		pinger.removeAll();
		for (ServerData server : servers) {
			server.setState(ServerData.State.PINGING);
			try {
				pinger.pingServer(server, () -> {
				}, () -> {
				}, EventLoopGroupHolder.remote(minecraft.options.useNativeTransport()));
			} catch (UnknownHostException exception) {
				server.setState(ServerData.State.UNREACHABLE);
			}
		}
	}

	private void join(ServerData server) {
		ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(server.ip), server, false, null);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawString(font, EaText.of("MULTIPLAYER"), 36, 22, UiTheme.TEXT, false);
		graphics.drawString(font, "Seven servers  ·  status refreshes automatically", 36, 36, UiTheme.MUTED, false);
		int left = 36;
		int cardWidth = width - 72;
		int top = 58 - scroll;
		graphics.enableScissor(0, 52, width, height - 40);
		for (int i = 0; i < servers.size(); i++) {
			int y = top + i * (CARD_HEIGHT + GAP);
			boolean inside = mouseX >= left && mouseX < left + cardWidth && mouseY >= y && mouseY < y + CARD_HEIGHT && mouseY < height - 40;
			hover[i] = Mth.lerp(0.18F, hover[i], inside ? 1.0F : 0.0F);
			ServerData server = servers.get(i);
			int color = featured[i] ? 0xF0141C18 : (hover[i] > 0.4F ? UiTheme.HOVER : UiTheme.PANEL);
			UiDraw.panel(graphics, left, y, cardWidth, CARD_HEIGHT, color);
			if (featured[i]) {
				graphics.fill(left, y + 8, left + 2, y + CARD_HEIGHT - 8, UiTheme.ACCENT);
			}
			ensureIcon(server);
			Identifier icon = icons.get(server.ip);
			if (icon != null) {
				graphics.blit(RenderPipelines.GUI_TEXTURED, icon, left + 14, y + 12, 0.0F, 0.0F, 40, 40, 64, 64, 64, 64, 0xFFFFFFFF);
			} else {
				graphics.fill(left + 14, y + 12, left + 54, y + 52, 0xFF1A1E1C);
			}
			int textX = left + 66;
			String name = featured[i] ? server.name + "   FEATURED" : server.name;
			graphics.drawString(font, name, textX, y + 12, featured[i] ? UiTheme.ACCENT : UiTheme.TEXT, false);
			graphics.enableScissor(textX, y + 24, left + cardWidth - 110, y + 40);
			Component motd = server.motd == null ? Component.literal(server.state() == ServerData.State.PINGING ? "Pinging..." : "No status") : server.motd;
			graphics.drawString(font, motd, textX, y + 26, UiTheme.MUTED, false);
			graphics.disableScissor();
			graphics.drawString(font, server.ip, textX, y + 42, UiTheme.MUTED, false);
			String status = statusText(server);
			int statusWidth = font.width(status);
			graphics.drawString(font, status, left + cardWidth - statusWidth - 16, y + 16, statusColor(server), false);
			if (server.state() == ServerData.State.SUCCESSFUL && server.ping >= 0L) {
				String ping = server.ping + " ms";
				graphics.drawString(font, ping, left + cardWidth - font.width(ping) - 16, y + 32, UiTheme.MUTED, false);
			} else if (server.state() == ServerData.State.PINGING) {
				int phase = (int) ((Util.getMillis() / 120L + i) % 8);
				graphics.fill(left + cardWidth - 48, y + 40, left + cardWidth - 48 + phase * 4, y + 43, UiTheme.ACCENT);
			}
		}
		graphics.disableScissor();
		drawNotices(graphics);
	}

	private String statusText(ServerData server) {
		return switch (server.state()) {
			case SUCCESSFUL -> server.players == null ? "Online" : server.players.online() + " / " + server.players.max();
			case UNREACHABLE -> "Offline";
			case INCOMPATIBLE -> "Incompatible";
			default -> "Pinging";
		};
	}

	private int statusColor(ServerData server) {
		return switch (server.state()) {
			case SUCCESSFUL -> UiTheme.ACCENT;
			case UNREACHABLE, INCOMPATIBLE -> UiTheme.DANGER;
			default -> UiTheme.MUTED;
		};
	}

	private void ensureIcon(ServerData server) {
		byte[] bytes = server.getIconBytes();
		if (bytes == null || bytes.length == 0 || icons.containsKey(server.ip) || iconsFailed.contains(server.ip)) {
			return;
		}
		try {
			NativeImage image = NativeImage.read(bytes);
			Identifier id = ExtraAbilities.id("dynamic/server_" + Integer.toUnsignedString(server.ip.hashCode()));
			minecraft.getTextureManager().register(id, new DynamicTexture(() -> server.name, image));
			icons.put(server.ip, id);
		} catch (Exception exception) {
			iconsFailed.add(server.ip);
		}
	}

	@Override
	public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		if (event.button() != 0) {
			return false;
		}
		int left = 36;
		int cardWidth = width - 72;
		int index = (int) ((event.y() - (58 - scroll)) / (CARD_HEIGHT + GAP));
		if (index < 0 || index >= servers.size()) {
			return false;
		}
		int y = 58 - scroll + index * (CARD_HEIGHT + GAP);
		if (event.x() >= left && event.x() < left + cardWidth && event.y() >= y && event.y() < y + CARD_HEIGHT && event.y() < height - 40) {
			join(servers.get(index));
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		int content = servers.size() * (CARD_HEIGHT + GAP);
		int view = height - 100;
		int max = Math.max(0, content - view);
		scroll = Mth.clamp(scroll - (int) Math.signum(scrollY) * 24, 0, max);
		return true;
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}
}
