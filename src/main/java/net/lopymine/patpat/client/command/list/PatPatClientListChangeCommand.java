//~ client_fabric_commands

package net.lopymine.patpat.client.command.list;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import lombok.experimental.ExtensionMethod;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.lopymine.patpat.client.command.argument.PlayerInfoListArgumentType;
import net.lopymine.patpat.client.command.argument.PlayerInfoListArgumentType.PlayerInfoList;
import net.lopymine.patpat.client.config.list.PatPatClientPlayerListConfig;
import net.lopymine.patpat.common.command.PatPatCommonListChangeCommand;
import net.lopymine.patpat.extension.ClientCommandExtension;
import java.util.*;

import static net.lopymine.patpat.client.command.PatPatClientCommandManager.argument;
import static net.lopymine.patpat.client.command.PatPatClientCommandManager.literal;

@ExtensionMethod(ClientCommandExtension.class)
public class PatPatClientListChangeCommand {

	private static final String PLAYER_ARGUMENT_NAME = "player";

	private PatPatClientListChangeCommand() {
		throw new IllegalStateException("Command class");
	}

	public static LiteralArgumentBuilder<FabricClientCommandSource> getAdd() {
		return literal("add")
				.then(argument(PLAYER_ARGUMENT_NAME, PlayerInfoListArgumentType.player(true))
						.executes(context -> onListChange(context, true)));
	}

	public static LiteralArgumentBuilder<FabricClientCommandSource> getRemove() {
		return literal("remove")
				.then(argument(PLAYER_ARGUMENT_NAME, PlayerInfoListArgumentType.player(false))
						.executes(context -> onListChange(context, false)));
	}

	private static int onListChange(CommandContext<FabricClientCommandSource> context, boolean add) {
		PatPatClientPlayerListConfig config = PatPatClientPlayerListConfig.getInstance();
		Map<UUID, String> map = config.getValues();
		PlayerInfoList playerInfoList = PlayerInfoListArgumentType.getPlayerInfo(PLAYER_ARGUMENT_NAME, context);
		UUID uuid = playerInfoList.uuid();
		String name = playerInfoList.nickname();

		PatPatCommonListChangeCommand.changeList(add, map, uuid, name, component -> context.sendMsg(component));

		config.saveAsync();
		return Command.SINGLE_SUCCESS;
	}

}
