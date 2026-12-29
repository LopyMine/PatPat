package net.lopymine.patpat.entrypoint.loader.server;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.lopymine.patpat.packet.*;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import net.minecraft.server.players.NameAndId;

public interface IServerModLoader {

	void registerServerCommands(Consumer<CommandDispatcher<CommandSourceStack>> consumer);

	void registerServerPlayerLogListener(ServerPlayerLogListener consumer);

	void registerOnServerStart(Runnable runnable);

	void registerOnServerStop(Runnable runnable);

	void registerServerPackets(Consumer<ServerPacketRegister> consumer);

	void sendPacketToPlayer(ServerPlayer player, BasePatPatPacket<?> packet);

	boolean hasPermission(ServerPlayer player, String permission);

	default Predicate<CommandSourceStack> hasPermission(String permission) {
		return context -> this.hasPermission(context.getPlayer(), permission);
	}

	default Command<CommandSourceStack> withPermission(String permission, Command<CommandSourceStack> command) {
		return command;
	}

	CompletableFuture<Boolean> hasOfflinePermission(
			NameAndId  profile,
			MinecraftServer server,
			String permission
	);

	void registerPermission(String permission);

	default boolean isPermissionRegistered(String permission) {
		return true;
	}

	interface ServerPacketRegister {

		<P extends BasePatPatPacket<P>> void register(PatPatPacketType<P> type, PacketRegistrationSide registrationSide, PatPatServerPacketHandler<P> handler);

		enum PacketRegistrationSide {

			C2S,
			S2C,
			BOTH

		}

		interface PatPatServerPacketHandler<T extends BasePatPatPacket<T>> {

			void handle(ServerPlayer player, T packet);

		}

	}

	interface ServerPlayerLogListener {

		void onLog(boolean loggedIn, Player player);

	}

}
