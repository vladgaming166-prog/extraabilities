package com.extraabilities.client.mixin;

import java.util.List;

import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.extraabilities.client.ui.EaText;
import com.extraabilities.client.ui.UiDraw;
import com.extraabilities.client.ui.UiTheme;
import com.extraabilities.client.ui.widget.EaButton;

import io.netty.channel.ChannelFuture;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;

@Mixin(ConnectScreen.class)
public abstract class ConnectScreenMixin extends Screen {
	@Shadow
	private Component status;
	@Shadow
	private volatile boolean aborted;
	@Shadow
	@Nullable
	private ChannelFuture channelFuture;
	@Shadow
	@Nullable
	private volatile Connection connection;
	@Shadow
	private Screen parent;
	@Shadow
	private long lastNarration;
	@Shadow
	private List<Renderable> renderables;

	protected ConnectScreenMixin() {
		super(Component.empty());
	}

	@Inject(method = "init", at = @At("HEAD"), cancellable = true)
	private void extraabilities$init(CallbackInfo ci) {
		ci.cancel();
		this.addRenderableWidget(new EaButton(this.width / 2 - 100, this.height / 2 + 40, 200, 28, "CANCEL", () -> {
			synchronized (this) {
				this.aborted = true;
				if (this.channelFuture != null) {
					this.channelFuture.cancel(true);
					this.channelFuture = null;
				}
				if (this.connection != null) {
					this.connection.disconnect(ConnectScreen.ABORT_CONNECTION);
				}
			}
			this.minecraft.setScreen(this.parent);
		}));
	}

	@Inject(method = "render", at = @At("HEAD"), cancellable = true)
	private void extraabilities$render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		ci.cancel();
		UiDraw.menuBackdrop(graphics, this.width, this.height, (Util.getMillis() % 20000L) / 1000.0F);
		long now = Util.getMillis();
		if (now - this.lastNarration > 2000L) {
			this.lastNarration = now;
			this.minecraft.getNarrator().saySystemNow(Component.translatable("narrator.joining"));
		}
		graphics.drawCenteredString(this.font, EaText.of("CONNECTING"), this.width / 2, this.height / 2 - 46, UiTheme.TEXT);
		graphics.drawCenteredString(this.font, this.status, this.width / 2, this.height / 2 - 24, UiTheme.MUTED);
		int width = 160;
		int x = this.width / 2 - width / 2;
		int y = this.height / 2 + 4;
		graphics.fill(x, y, x + width, y + 3, 0xFF242826);
		int phase = (int) ((now / 16L) % (width + 40)) - 20;
		graphics.fill(Math.max(x, x + phase), y, Math.min(x + width, x + phase + 36), y + 3, UiTheme.ACCENT);
		for (Renderable renderable : this.renderables) {
			renderable.render(graphics, mouseX, mouseY, partialTick);
		}
	}
}
