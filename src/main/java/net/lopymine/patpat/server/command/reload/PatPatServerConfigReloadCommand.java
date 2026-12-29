package net.lopymine.patpat.server.command.reload;

import lombok.experimental.ExtensionMethod;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import java.util.concurrent.atomic.AtomicReference;
import net.lopymine.patpat.entrypoint.ServerMultiLoader;
import net.lopymine.patpat.extension.CommandExtension;
import net.lopymine.patpat.common.config.PatPatConfigManager;
import net.lopymine.patpat.server.ratelimit.PatPatServerRateLimitManager;
import net.lopymine.patpat.server.config.PatPatServerConfig;
import net.lopymine.patpat.utils.CommandText;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import static net.lopymine.patpat.server.command.PatPatServerCommandManager.*;
import static net.minecraft.commands.Commands.literal;

@ExtensionMethod(CommandExtension.class)
public class PatPatServerConfigReloadCommand {

	private PatPatServerConfigReloadCommand() {
		throw new IllegalStateException("Command class");
	}

	public static LiteralArgumentBuilder<CommandSourceStack> get() {
		return literal("reload")
				.requires(permission("reload"))
				.executes(checked("reload", PatPatServerConfigReloadCommand::reload));
	}

	public static int reload(CommandContext<CommandSourceStack> context) {
		AtomicReference<String> brokenConfig = new AtomicReference<>();
		PatPatConfigManager.reloadServer(brokenConfig::set);
		PatPatServerRateLimitManager.reloadTask();

		String backup = brokenConfig.get();
		if (backup != null) {
			context.sendMsg(CommandText.goldenArgs("reload.broken", backup).finish().withStyle(ChatFormatting.RED));
			return 0;
		}

		Component text = CommandText.text("reload").finish();
		context.sendMsg(text);

		String permission = PatPatServerConfig.getInstance().getRateLimitConfig().getPermissionBypass();
		if (!ServerMultiLoader.getInstance().isPermissionRegistered(permission)) {
			context.sendMsg(CommandText.goldenArgs("reload.permission_restart", permission).finish());
		}
		return Command.SINGLE_SUCCESS;
	}
}
