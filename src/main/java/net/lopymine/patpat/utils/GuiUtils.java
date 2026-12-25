package net.lopymine.patpat.utils;

import java.util.Locale;
import lombok.experimental.UtilityClass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.*;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

@UtilityClass
public class GuiUtils {

	public static void drawTexture(GuiGraphicsExtractor graphics, Identifier texture, int x, int y, float u, float v, int width, int height, int regionWidth, int regionHeight, int textureWidth, int textureHeight, int color) {
		//? if >=26.4 {
		graphics.blit(GuiPipeline.TEXTURED, texture, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, color);
		//?} else {
		/*graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture, x, y, u, v, width, height, regionWidth, regionHeight, textureWidth, textureHeight, color);
		*///?}
	}

	public static void drawCenteredText(GuiGraphicsExtractor graphics, Font font, String text, float centerX, float y, float scale, int color, boolean shadow) {
		graphics.pose().pushMatrix();
		graphics.pose().translate(centerX, y);
		graphics.pose().scale(scale, scale);
		graphics.text(font, text, -font.width(text) / 2, 0, color, shadow);
		graphics.pose().popMatrix();
	}

	public static String trim(Font font, String text, int maxWidth) {
		if (font.width(text) <= maxWidth) {
			return text;
		}
		return font.plainSubstrByWidth(text, maxWidth - font.width("...")) + "...";
	}

	public static void playSound(SoundEvent sound, float pitch, float volume) {
		//? if >=26.4 {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(sound), pitch, volume));
		//?} else {
		/*Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
		*///?}
	}

	public static String formatNumber(long number) {
		return String.format(Locale.ROOT, "%,d", number).replace(',', ' ');
	}

	public static String formatCompactNumber(long number) {
		if (number < 1_000) {
			return String.valueOf(number);
		}
		if (number < 1_000_000) {
			return formatCompactNumber(number / 1_000D, "k");
		}
		return formatCompactNumber(number / 1_000_000D, "M");
	}

	private static String formatCompactNumber(double number, String suffix) {
		double rounded = Math.floor(number * 10D) / 10D;
		return (rounded >= 100D || rounded == Math.floor(rounded) ? String.valueOf((long) rounded) : String.valueOf(rounded)) + suffix;
	}
}
