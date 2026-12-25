package net.lopymine.patpat.mixin;

import net.lopymine.patpat.client.screen.stats.PatStatsPodiumScreen;
import net.lopymine.patpat.translation.PatTranslation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PauseScreen.class, TitleScreen.class})
public abstract class PatStatsTestButtonMixin extends Screen {

	protected PatStatsTestButtonMixin(Component title) {
		super(title);
	}

	@Inject(at = @At("TAIL"), method = "init")
	private void addPatStatsTestButton(CallbackInfo ci) {
		this.addRenderableWidget(Button.builder(PatTranslation.text("stats.test_button"), button -> Minecraft.getInstance().gui.setScreen(new PatStatsPodiumScreen(this)))
				.bounds(4, 4, 110, 20)
				.build());
	}
}
