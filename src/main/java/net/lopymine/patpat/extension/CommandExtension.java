package net.lopymine.patpat.extension;

//import me.lucko.fabric.api.permissions.v0.Permissions;
import net.lopymine.patpat.entrypoint.ServerMultiLoader;
import net.lopymine.patpat.server.command.PatPatServerCommandManager;
import net.lopymine.patpat.utils.*;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import com.mojang.brigadier.context.CommandContext;
import net.minecraft.server.level.ServerPlayer;

//? if >=1.21.11 {
import net.minecraft.server.permissions.*;
import net.minecraft.server.permissions.Permission.HasCommandLevel;
//?}

public class CommandExtension {

	private CommandExtension() {
		throw new IllegalStateException("Extension class");
	}

	public static void sendMsg(CommandContext<CommandSourceStack> source, String feedback) {
		sendMsg(source, feedback, false);
	}

	public static void sendMsg(CommandContext<CommandSourceStack> source, String feedback, boolean broadcastToOps) {
		sendMsg(source, TextUtils.literal(feedback), broadcastToOps);
	}

	public static void sendMsg(CommandContext<CommandSourceStack> source, Component text) {
		sendMsg(source, text, false);
	}

	public static void sendMsg(CommandContext<CommandSourceStack> source, Component text, boolean broadcastToOps) {
		source.getSource().sendSuccess(/*? if >=1.20 {*/() -> /*?}*/ PatPatServerCommandManager.PATPAT_ID.copy().append(text), broadcastToOps);
	}

	public static boolean hasPatPatPermission(CommandSourceStack context, String permission) {
		//? if >=1.19 {
		ServerPlayer player = context.getPlayer();
		//?} else {
		/*ServerPlayer player = context.getEntity() instanceof ServerPlayer serverPlayer ? serverPlayer : null;
		*///?}
		if (player == null) {
			//? if >=1.21.11 {
			return context.permissions().hasPermission(new HasCommandLevel(PermissionLevel.GAMEMASTERS));
			//?} else {
			/*return context.hasPermission(2);
			*///?}
		}
		return ServerMultiLoader.getInstance().hasPermission(player, permission);
	}

}
