package net.lopymine.patpat.utils;

import java.util.Locale;
import lombok.experimental.UtilityClass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;

@UtilityClass
public class GuiUtils {

	public static Button createButton(Component text, int x, int y, int width, int height, Button.OnPress onPress) {
		//? if >=1.19.3 {
		return Button.builder(text, onPress).bounds(x, y, width, height).build();
		//?} else {
		/*return new Button(x, y, width, height, text, onPress);
		*///?}
	}

	public static void setPosition(Button button, int x, int y) {
		//? if >=1.19.3 {
		button.setX(x);
		button.setY(y);
		//?} else {
		/*button.x = x;
		button.y = y;
		*///?}
	}

	public static String trim(Font font, String text, int maxWidth) {
		if (font.width(text) <= maxWidth) {
			return text;
		}
		return font.plainSubstrByWidth(text, maxWidth - font.width("...")) + "...";
	}

	public static void playSound(SoundEvent sound, float pitch, float volume) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
	}

	public static int scaleColor(int color, float scale) {
		int red = (int) ((color >> 16 & 255) * scale);
		int green = (int) ((color >> 8 & 255) * scale);
		int blue = (int) ((color & 255) * scale);
		return color & 0xFF000000 | red << 16 | green << 8 | blue;
	}

	public static int multiplyColors(int first, int second) {
		int result = 0;
		for (int shift = 0; shift < 32; shift += 8) {
			result |= (first >>> shift & 255) * (second >>> shift & 255) / 255 << shift;
		}
		return result;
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
