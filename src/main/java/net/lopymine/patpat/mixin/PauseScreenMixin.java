package net.lopymine.patpat.mixin;

import java.util.function.Supplier;
import net.lopymine.patpat.client.config.PatPatClientConfig;
import net.lopymine.patpat.client.screen.stats.PatStatsSelectionScreen;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(PauseScreen.class)
public class PauseScreenMixin {

	@ModifyVariable(at = @At("HEAD"), method = "openScreenButton", argsOnly = true)
	private Supplier<Screen> openStatsSelection(Supplier<Screen> supplier) {
		return () -> {
			Screen screen = supplier.get();
			if (screen instanceof StatsScreen && PatPatClientConfig.getInstance().getMainConfig().isModEnabled()) {
				return new PatStatsSelectionScreen((PauseScreen) (Object) this);
			}
			return screen;
		};
	}
}
