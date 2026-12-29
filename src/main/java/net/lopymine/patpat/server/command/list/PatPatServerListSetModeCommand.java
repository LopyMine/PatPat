package net.lopymine.patpat.server.command.list;

import lombok.experimental.ExtensionMethod;
import com.mojang.brigadier.Command;
import net.minecraft.commands.arguments.StringArgument;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.lopymine.patpat.entity.ListMode;
import net.lopymine.patpat.server.config.PatPatServerConfig;
import net.lopymine.patpat.extension.*;
import net.lopymine.patpat.utils.*;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionContext;
//? if >=26.4 {
import net.minecraft.commands.suggestions.SuggestionProviders;
//?}
import net.minecraft.network.chat.*;

import static net.minecraft.commands.Commands.argument;
import static net.lopymine.patpat.server.command.PatPatServerCommandManager.*;
import static net.minecraft.commands.Commands.literal;

@ExtensionMethod({TextExtension.class, CommandExtension.class})
public class PatPatServerListSetModeCommand {

	private PatPatServerListSetModeCommand() {
		throw new IllegalStateException("Command class");
	}

	public static LiteralArgumentBuilder<CommandSourceStack> get() {
		return literal("set")
				.requires(permission("list.set"))
				.then(argument("mode", StringArgument.word())
                .suggests(
		                //? if >=26.4 {
		                SuggestionProviders.serverOnly((_, _, builder) -> SuggestionContext.suggest(ListMode.VALUES, builder))
		                //?} else {
		                /*((context, builder) -> SuggestionContext.suggest(ListMode.VALUES, builder))
		                 *///?}
                )
                .executes(checked("list.set", PatPatServerListSetModeCommand::setListMode)));
	}

	public static int setListMode(CommandContext<CommandSourceStack> context) {
		String modeId = StringArgument.getString(context, "mode");
		PatPatServerConfig config = PatPatServerConfig.getInstance();
		ListMode listMode = ListMode.getById(modeId);
		if (config.getListMode() == listMode) {
			Component text = CommandText.goldenArgs(
					"list.set.already",
					listMode == null ? "null" : listMode.getText()
			).finish();
			context.sendMsg(text);
			return 0;
		}

		boolean success = listMode != null;
		if (success) {
			config.setListMode(listMode);
			config.saveAsync();
		}

		String result = success ? "success" : "failed";
		String key = String.format("list.set.%s", result);
		Object arg = success ? listMode.getText() : modeId;

		Component text = CommandText.goldenArgs(key, arg).finish();
		context.sendMsg(text);

		return success ? Command.SINGLE_SUCCESS : 0;
	}
}
