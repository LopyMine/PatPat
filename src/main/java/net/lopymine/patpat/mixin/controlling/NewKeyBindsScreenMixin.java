package net.lopymine.patpat.mixin.controlling;

//? if controlling {

import com.blamejared.controlling.client.NewKeyBindsScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.lopymine.patpat.client.keybinding.PatPatClientKeybindingManager;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NewKeyBindsScreen.class)
public abstract class NewKeyBindsScreenMixin extends KeyBindsScreen {

	public NewKeyBindsScreenMixin(Screen lastScreen, Options options) {
		super(lastScreen, options);
	}

	@Inject(at = @At("HEAD"), method = "keyPressed", cancellable = true)
	private void handlePatPatKeybindingOnKeyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		PatPatClientKeybindingManager.handlePatPatKeybindingOnKeyPressed(this.selectedKey, this, InputConstants.getKey(event), () -> cir.setReturnValue(true));
	}

	@Inject(at = @At("HEAD"), method = "keyReleased", cancellable = true)
	private void handlePatPatKeybindingOnKeyReleased(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		PatPatClientKeybindingManager.handlePatPatKeybindingOnKeyReleased(this.selectedKey, this, () -> cir.setReturnValue(true));
	}

}
//?}
