package net.lopymine.patpat.mixin;

import net.lopymine.patpat.client.config.PatPatClientConfig;
import net.lopymine.patpat.client.keybinding.*;
import net.lopymine.patpat.client.screen.stats.PatStatsSelectionScreen;
import net.lopymine.patpat.tests.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.lopymine.patpat.client.manager.PatPatClientManager;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {

	@Shadow
	public Screen screen;

	@Inject(method = "tick", at = @At("HEAD"))
	private void tickPatCooldown(CallbackInfo ci) {
		int tick = PatPatClientManager.getPatCooldown();
		if (--tick >= 0) {
			PatPatClientManager.setPatCooldown(tick);
		}
		PatPatTestClientAgent.onClientTick();
	}

	@Inject(at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;rightClickDelay:I", ordinal = 0, opcode = Opcodes.GETFIELD), method = "tick")
	private void continuePatsWhenPressed(CallbackInfo ci) {
		PatPatClientManager.requestPat();
	}

	@ModifyVariable(at = @At("HEAD"), method = "setScreen", argsOnly = true)
	private Screen openStatsSelection(Screen newScreen) {
		if (newScreen instanceof StatsScreen && this.screen instanceof PauseScreen && PatPatClientConfig.getInstance().getMainConfig().isModEnabled()) {
			return new PatStatsSelectionScreen(this.screen);
		}
		return newScreen;
	}

	@Inject(at = @At("HEAD"), method = "setScreen")
	private void clearPatPatKeybinding(Screen screen, CallbackInfo ci) {
		PatPatKeybinding patKeybinding = PatPatClientKeybindingManager.getPatKeybinding();
		if (patKeybinding == null) {
			return;
		}
		patKeybinding.refreshPressedState();
	}

	@Inject(at = @At("HEAD"), method = "close")
	private void testLogOnClosing(CallbackInfo ci) {
		if (!PatPatTestMode.isEnabled()) {
			return;
		}
		PatPatTestAgent.LOGGER.info("Closing the game...", new Exception());
	}

}
