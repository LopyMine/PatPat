package net.lopymine.patpat.utils;

import java.util.*;
import java.util.stream.Stream;
import lombok.experimental.ExtensionMethod;
import net.lopymine.patpat.client.config.list.PatPatClientPlayerListConfig;
import net.lopymine.patpat.extension.GameProfileExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.*;

@ExtensionMethod(GameProfileExtension.class)
public class ClientNetworkUtils {

	private ClientNetworkUtils() {
		throw new IllegalStateException("Utility class");
	}

	public static List<String> getOnlinePlayerNames() {
		ClientPacketListener networkHandler = Minecraft.getInstance().getConnection();
		if (networkHandler == null) {
			return Collections.emptyList();
		}
		return networkHandler.getOnlinePlayers().stream().map(playerInfo -> GameProfileExtension.getName(playerInfo.getProfile())).toList();
	}

	public static List<String> getOnlinePlayersFromUuids() {
		ClientPacketListener networkHandler = Minecraft.getInstance().getConnection();
		if (networkHandler == null) {
			return Collections.emptyList();
		}

		return PatPatClientPlayerListConfig.getInstance().getValues().entrySet().stream().flatMap(entry -> {
			PlayerInfo playerListEntry = networkHandler.getPlayerInfo(entry.getKey());
			if (playerListEntry == null) {
				return Stream.of(entry.getValue());
			}
			return Stream.of(playerListEntry.getProfile().getName());
		}).toList();
	}
}
