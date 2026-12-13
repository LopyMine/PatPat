package net.lopymine.patpat.server.command.ratelimit;

import com.mojang.authlib.GameProfile;
import lombok.experimental.ExtensionMethod;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.lopymine.patpat.extension.*;
import net.lopymine.patpat.server.config.sub.PatPatServerRateLimitConfig;
import net.lopymine.patpat.server.ratelimit.PatPatServerRateLimitManager;
import net.lopymine.patpat.server.config.*;
import net.lopymine.patpat.translation.PatTranslation;
import net.lopymine.patpat.utils.*;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.*;
import net.minecraft.network.chat.HoverEvent.Action;

import java.util.Collection;
import net.minecraft.server.players.NameAndId;

import static net.minecraft.commands.Commands.argument;
import static net.lopymine.patpat.server.command.PatPatServerCommandManager.permission;
import static net.minecraft.commands.Commands.literal;

@ExtensionMethod({CommandExtension.class, PlayerExtension.class, GameProfileExtension.class})
public class PatPatServerRateLimitInfoCommand {

	public static final String PROFILE_KEY = "profile";

	private PatPatServerRateLimitInfoCommand() {
		throw new IllegalStateException("Command class");
	}

	public static LiteralArgumentBuilder<CommandSourceStack> get() {
		return literal("info")
				.requires(permission("ratelimit.info"))
				.executes(PatPatServerRateLimitInfoCommand::info)
				.then(argument(PROFILE_KEY, GameProfileArgument.gameProfile())
						//? if >=26.4 {
						/*.suggests(net.minecraft.commands.suggestions.SuggestionProviders.serverOnly((server, suggestionContext, builder) -> SharedSuggestionProvider.suggest(server.getPlayerNames(), builder)))
						*///?} else {
						.suggests((context, builder) -> SharedSuggestionProvider.suggest(context.getSource().getOnlinePlayerNames(), builder))
						//?}
						.executes(PatPatServerRateLimitInfoCommand::infoWithUser)
				);
	}

	public static int info(CommandContext<CommandSourceStack> context) {
		PatPatServerRateLimitConfig config = PatPatServerConfig.getInstance().getRateLimitConfig();

		Component statusComponent = PatTranslation.text("formatter.enabled_or_disabled." + config.isEnabled()).withStyle(ChatFormatting.GOLD);
		Object limitComponent = config.getTokenLimit();
		Object incrementComponent = config.getTokenIncrement();
		Object intervalComponent = config.getTokenIncrementInterval().toString();
		Object permissionComponent = TextUtils.literal(config.getPermissionBypass()).withStyle(
				Style.EMPTY.withHoverEvent(CommandText.getHoverEvent(
								Action.SHOW_TEXT,
								CommandText.text("ratelimit.info.permission_bypass.copy").finish()
						)).withClickEvent(CommandText.getClickEvent(
								ClickEvent.Action.COPY_TO_CLIPBOARD,
								config.getPermissionBypass()
						)).withColor(ChatFormatting.GOLD)
		);

		context.sendMsg(CommandText.goldenArgs("ratelimit.info.status", statusComponent).finish());
		context.sendMsg(CommandText.goldenArgs("ratelimit.info.limit", limitComponent).finish());
		context.sendMsg(CommandText.goldenArgs("ratelimit.info.increment", incrementComponent).finish());
		context.sendMsg(CommandText.goldenArgs("ratelimit.info.interval", intervalComponent).finish());
		context.sendMsg(CommandText.goldenArgs("ratelimit.info.permission_bypass", permissionComponent).finish());
		return Command.SINGLE_SUCCESS;
	}

	public static int infoWithUser(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		Collection<net.minecraft.server.players.NameAndId> profiles = GameProfileArgument.getGameProfiles(context, PROFILE_KEY);
		if (profiles.size() != 1) {
			Component text = CommandText.text("error.only_one_player").finish();
			context.sendMsg(text);
		}

		PatPatServerRateLimitConfig config = PatPatServerConfig.getInstance().getRateLimitConfig();
		net.minecraft.server.players.NameAndId profile = profiles.iterator().next();
		//? if >=26.4 {
		/*if (!java.util.List.of(context.getSource().getServer().getPlayerNames()).contains(profile.getName())) {
		*///?} else {
		if (!context.getSource().getOnlinePlayerNames().contains(profile.getName())) {
		//?}
			Component text = CommandText.goldenArgs("error.player_not_exist", profile.getName()).finish();
			context.sendMsg(text);
			return 0;
		}

		int availablePats = PatPatServerRateLimitManager.getAvailablePats(profile.getUUID());
		profile.hasPermission(context.getSource().getServer(), config.getPermissionBypass()).thenAcceptAsync(result -> {
			Object arg = result ?
					CommandText.text("ratelimit.info.tokens.bypass").finish().withStyle(ChatFormatting.GOLD)
					:
					availablePats;

			sendInfo(context, profile, arg);
		});
		return Command.SINGLE_SUCCESS;
	}

	private static void sendInfo(CommandContext<CommandSourceStack> context, NameAndId profile, Object tokens) {
		Component text = CommandText.goldenArgs("ratelimit.info.player", profile.getName()).finish();
		context.sendMsg(text);
		Component text2 = CommandText.goldenArgs("ratelimit.info.tokens", tokens).finish();
		context.sendMsg(text2);
	}
}
