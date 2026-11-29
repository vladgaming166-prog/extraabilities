package com.extraabilities.client.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.extraabilities.servers.FixedServers;

import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;

@Mixin(ServerList.class)
public class ServerListMixin {
	@Shadow
	private List<ServerData> serverList;
	@Shadow
	private List<ServerData> hiddenServerList;

	@Inject(method = "load", at = @At("RETURN"))
	private void extraabilities$load(CallbackInfo ci) {
		replace();
	}

	@Inject(method = "save", at = @At("HEAD"))
	private void extraabilities$save(CallbackInfo ci) {
		if (!alreadyFixed()) {
			replace();
		}
	}

	@Inject(method = "add", at = @At("HEAD"), cancellable = true)
	private void extraabilities$add(ServerData server, boolean hidden, CallbackInfo ci) {
		ci.cancel();
	}

	@Inject(method = "remove", at = @At("HEAD"), cancellable = true)
	private void extraabilities$remove(ServerData server, CallbackInfo ci) {
		ci.cancel();
	}

	@Inject(method = "swap", at = @At("HEAD"), cancellable = true)
	private void extraabilities$swap(int a, int b, CallbackInfo ci) {
		ci.cancel();
	}

	@Inject(method = "replace", at = @At("HEAD"), cancellable = true)
	private void extraabilities$replace(int id, ServerData data, CallbackInfo ci) {
		ci.cancel();
	}

	@Inject(method = "unhide", at = @At("HEAD"), cancellable = true)
	private void extraabilities$unhide(String ip, CallbackInfoReturnable<ServerData> cir) {
		cir.setReturnValue(null);
	}

	private void replace() {
		serverList.clear();
		hiddenServerList.clear();
		for (FixedServers.Entry entry : FixedServers.all()) {
			ServerData data = new ServerData(entry.name(), entry.address(), ServerData.Type.OTHER);
			serverList.add(data);
		}
	}

	private boolean alreadyFixed() {
		if (!hiddenServerList.isEmpty()) {
			return false;
		}
		var entries = FixedServers.all();
		if (serverList.size() != entries.size()) {
			return false;
		}
		for (int i = 0; i < entries.size(); i++) {
			ServerData data = serverList.get(i);
			FixedServers.Entry entry = entries.get(i);
			if (data == null || !entry.address().equals(data.ip) || !entry.name().equals(data.name)) {
				return false;
			}
		}
		return true;
	}
}
