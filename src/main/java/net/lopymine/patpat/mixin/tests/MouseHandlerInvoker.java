package net.lopymine.patpat.mixin.tests;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MouseHandler.class)
public interface MouseHandlerInvoker {

	@Invoker("onMove")
	//? if >=26.3 {
	void invokeOnMove(long window, double x, double y, double deltaX, double deltaY);
	//?} else {
	/*void invokeOnMove(long window, double x, double y);
	*///?}

	@Invoker("onScroll")
	void invokeOnScroll(long window, double x, double y);

	@Invoker("onButton")
	void invokeOnButton(long window, net.minecraft.client.input.MouseButtonInfo info, int action);

}
