package com.extraabilities.client.mixin;

import java.util.Collection;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.extraabilities.client.resource.ForcedPackManager;

import net.minecraft.server.packs.repository.PackRepository;

@Mixin(PackRepository.class)
public class PackRepositoryMixin {
	@ModifyVariable(method = "setSelected", at = @At("HEAD"), argsOnly = true)
	private Collection<?> extraabilities$filter(Collection<?> packs) {
		return ForcedPackManager.filterIds(packs);
	}

	@Inject(method = "addPack", at = @At("HEAD"), cancellable = true)
	private void extraabilities$add(String id, CallbackInfoReturnable<Boolean> cir) {
		if (!ForcedPackManager.allowAdd(id)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "removePack", at = @At("HEAD"), cancellable = true)
	private void extraabilities$remove(String id, CallbackInfoReturnable<Boolean> cir) {
		if (!ForcedPackManager.allowRemove(id)) {
			cir.setReturnValue(false);
		}
	}
}
