package net.lopymine.patpat.mixin.tests;

import com.mojang.blaze3d.platform.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.lopymine.patpat.tests.PatPatTestMode;

@Mixin(Window.class)
public class WindowMixin {

	//? if >=26.3 {
	@Inject(method = "onFocus", at = @At("HEAD"), cancellable = true)
	private void keepWindowFocusedDuringTests(boolean value, CallbackInfo ci) {
		if (PatPatTestMode.isEnabled() && !value) {
			ci.cancel();
		}
	}

	@Inject(method = "onIconified", at = @At("HEAD"), cancellable = true)
	private void keepWindowRestoredDuringTests(boolean value, CallbackInfo ci) {
		if (PatPatTestMode.isEnabled() && value) {
			ci.cancel();
		}
	}
	//?} else {
	/*@Inject(method = {"onFocus", "onEnter"}, at = @At("HEAD"), cancellable = true)
	private void keepWindowFocusedDuringTests(long window, boolean value, CallbackInfo ci) {
		if (PatPatTestMode.isEnabled() && !value) {
			ci.cancel();
		}
	}

	@Inject(method = "onIconify", at = @At("HEAD"), cancellable = true)
	private void keepWindowRestoredDuringTests(long window, boolean value, CallbackInfo ci) {
		if (PatPatTestMode.isEnabled() && value) {
			ci.cancel();
		}
	}
	*///?}
}
