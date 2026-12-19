package net.lopymine.patpat.client.command.argument;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import lombok.experimental.ExtensionMethod;
import net.lopymine.patpat.client.command.PatPatClientCommandManager;
import net.lopymine.patpat.client.command.argument.PlayerInfoListArgumentType.PlayerInfoList;
import net.lopymine.patpat.client.config.list.PatPatClientPlayerListConfig;
import net.lopymine.patpat.extension.GameProfileExtension;
import net.lopymine.patpat.utils.CommandText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.commands.suggestions.SuggestionContext;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.CompletableFuture;

@ExtensionMethod(GameProfileExtension.class)
public class PlayerInfoListArgumentType implements ArgumentType<PlayerInfoList> {

	public static final DynamicCommandExceptionType FAILED_PARSING = new DynamicCommandExceptionType(o -> CommandText.text("error.failed_when_parsing", o).finish());
	public static final DynamicCommandExceptionType UNKNOWN_PLAYER = new DynamicCommandExceptionType(o -> CommandText.text("error.player_not_exist", o).finish());
	private static final Collection<String> EXAMPLES = Arrays.asList("LopyMine", "nikita51", "192e3748-12d5-4573-a8a5-479cd394a1dc", "7b829ed5-9b74-428f-9b4d-ede06975fbc1");

	private final boolean onAdd;

	private PlayerInfoListArgumentType(boolean onAdd) {
		this.onAdd = onAdd;
	}

	public static @NotNull PlayerInfoListArgumentType player(boolean onAdd) {
		return new PlayerInfoListArgumentType(onAdd);
	}

	public static <S> PlayerInfoList getPlayerInfo(String name, @NotNull CommandContext<S> context) {
		return context.getArgument(name, PlayerInfoList.class);
	}

	@Override
	public PlayerInfoList parse(@NotNull StringReader reader) throws CommandSyntaxException {
		String arg = reader.readUnquotedString();
		PatPatClientCommandManager.LOGGER.debug("Parsing PlayerInfo from PlayerInfoArgumentType: {}", arg);
		UUID uuid = null;
		try {
			uuid = UUID.fromString(arg);
		} catch (IllegalArgumentException _) {
			// NO-OP
		}

		ClientPacketListener networkHandler = Minecraft.getInstance().getConnection();
		if (networkHandler != null) {
			PlayerInfo playerInfo = uuid != null ? networkHandler.getPlayerInfo(uuid) : networkHandler.getPlayerInfo(arg);
			if (playerInfo != null) {
				GameProfile profile = playerInfo.getProfile();
				PlayerInfoList result = new PlayerInfoList(profile.getName(), profile.getUUID());
				PatPatClientCommandManager.LOGGER.debug("Found online PlayerInfo by {}: {}", uuid != null ? "uuid" : "nickname", result);
				return result;
			}
		} else if (this.onAdd) {
			PatPatClientCommandManager.LOGGER.debug("networkHandler is null, cannot parse PlayerInfo from PlayerInfoArgumentType!");
			throw FAILED_PARSING.createWithContext(reader, reader.getString());
		}

		if (!this.onAdd) {
			Map<UUID, String> values = PatPatClientPlayerListConfig.getInstance().getValues();
			if (uuid != null) {
				String nickname = values.get(uuid);
				if (nickname != null) {
					PlayerInfoList result = new PlayerInfoList(nickname, uuid);
					PatPatClientCommandManager.LOGGER.debug("Found offline PlayerInfo by uuid: {}", result);
					return result;
				}
			} else {
				for (Map.Entry<UUID, String> entry : values.entrySet()) {
					if (entry.getValue().equals(arg)) {
						PlayerInfoList result = new PlayerInfoList(entry.getValue(), entry.getKey());
						PatPatClientCommandManager.LOGGER.debug("Found offline PlayerInfo by nickname: {}", result);
						return result;
					}
				}
			}
		}
		throw UNKNOWN_PLAYER.createWithContext(reader, arg);
	}

	@Override
	public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
		ClientPacketListener connection = Minecraft.getInstance().getConnection();
		if (connection == null) {
			return builder.buildFuture();
		}

		String prefix = builder.getRemaining().toLowerCase();
		List<String> names = new ArrayList<>();
		List<String> uuids = new ArrayList<>();

		PatPatClientPlayerListConfig listConfig = PatPatClientPlayerListConfig.getInstance();
		if (this.onAdd) {
			for (net.minecraft.client.multiplayer.PlayerInfo player : connection.getOnlinePlayers()) {
				GameProfile profile = player.getProfile();
				if (listConfig.contains(profile.id())) {
					continue;
				}
				String name = profile.name();
				if (name.toLowerCase().startsWith(prefix)) {
					names.add(name);
				} else if (names.isEmpty()) {
					String uuid = profile.id().toString();
					if (uuid.startsWith(prefix)) {
						uuids.add(uuid);
					}
				}

			}
			return SuggestionContext.suggest(names.isEmpty() ? uuids : names, builder);
		} else {
			for (Map.Entry<UUID, String> entry : listConfig.getValues().entrySet()) {
				PlayerInfo playerInfo = connection.getPlayerInfo(entry.getKey());
				if (playerInfo == null) {
					String name = entry.getValue();
					if (name.toLowerCase().startsWith(prefix)) {
						names.add(name);
					}
					continue;
				}
				String name = playerInfo.getProfile().name();
				if (name.toLowerCase().startsWith(prefix)) {
					names.add(name);
				}
				if (!names.isEmpty()) {
					continue;
				}
				String uuid = playerInfo.getProfile().id().toString();
				if (uuid.startsWith(prefix)) {
					uuids.add(uuid);
				}
			}
		}
		return SuggestionContext.suggest(names.isEmpty() ? uuids : names, builder);
	}

	@Override
	public Collection<String> getExamples() {
		return EXAMPLES;
	}

	public record PlayerInfoList(String nickname, UUID uuid) {
		@Override
		public @NotNull String toString() {
			return "PlayerInfo{" +
					"nickname='" + this.nickname + '\'' +
					", uuid=" + this.uuid +
					'}';
		}
	}
}
