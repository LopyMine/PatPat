//~ client_fabric_commands

package net.lopymine.patpat.client.command.ignore;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Objects;
import lombok.experimental.ExtensionMethod;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.lopymine.patpat.client.command.argument.EntityTypeArgumentType;
import net.lopymine.patpat.client.config.list.PatPatClientIgnoreMobListConfig;
import net.lopymine.patpat.extension.ClientCommandExtension;
import net.lopymine.patpat.utils.*;
import net.minecraft.commands.suggestions.SuggestionContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import static net.lopymine.patpat.client.command.PatPatClientCommandManager.argument;
import static net.lopymine.patpat.client.command.PatPatClientCommandManager.literal;

@ExtensionMethod(ClientCommandExtension.class)
public class PatPatClientIgnoreCommand {

	private static final String ENTITY_TYPE_ARGUMENT_NAME = "entity";

	private PatPatClientIgnoreCommand() {
		throw new IllegalStateException("Command class");
	}

	public static LiteralArgumentBuilder<FabricClientCommandSource> get() {
		return literal("ignore")
				.then(getAdd())
				.then(getRemove());
	}

	public static LiteralArgumentBuilder<FabricClientCommandSource> getAdd() {
		return literal("add")
				.then(argument(ENTITY_TYPE_ARGUMENT_NAME, EntityTypeArgumentType.entityType(true))
						.executes(context -> onIgnoreChange(context, true)));
	}

	public static LiteralArgumentBuilder<FabricClientCommandSource> getRemove() {
		return literal("remove")
				.then(argument(ENTITY_TYPE_ARGUMENT_NAME, EntityTypeArgumentType.entityType(false))
						.executes(context -> onIgnoreChange(context, false)));
	}

	private static int onIgnoreChange(CommandContext<FabricClientCommandSource> context, boolean add) {
		EntityType<?> entityType = EntityTypeArgumentType.getEntityType(ENTITY_TYPE_ARGUMENT_NAME, context);
		PatPatClientIgnoreMobListConfig config = PatPatClientIgnoreMobListConfig.getInstance();
		boolean success = add ? config.addMob(entityType) : config.removeMob(entityType);
		String entityTypeStringed = Objects.requireNonNull(VersionedThings.ENTITY_TYPE.getKey(entityType)).toString();
		Component text;
		if (success) {
			config.saveAsync();
		}
		String key = "ignore."+ (add ? "add" : "remove") + (success ? ".success" : ".already");
		text = CommandText.goldenArgs(key, entityTypeStringed).finish();
		context.sendMsg(text);
		return Command.SINGLE_SUCCESS;
	}

}
