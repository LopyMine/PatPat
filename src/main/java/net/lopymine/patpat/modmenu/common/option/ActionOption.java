package net.lopymine.patpat.modmenu.common.option;

import java.util.function.Consumer;
import lombok.Getter;
import lombok.experimental.SuperBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Getter
@SuperBuilder
public class ActionOption extends AbstractPatOption<Consumer<Screen>> {

	private final Component text;
	private final Consumer<Screen> action;

}
