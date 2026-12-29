package net.lopymine.patpat.server.config;

import java.util.function.*;
import lombok.*;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.lopymine.patpat.*;
import net.lopymine.patpat.client.config.resourcepack.*;
import net.lopymine.patpat.common.Version;
import net.lopymine.patpat.common.config.*;
import net.lopymine.patpat.logger.PatLogger;
import net.lopymine.patpat.server.config.sub.PatPatServerRateLimitConfig;
import net.lopymine.patpat.utils.*;

import java.io.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;

import static net.lopymine.patpat.utils.CodecUtils.option;

@Getter
@AllArgsConstructor
public class PatPatServerConfig {

	public static final Codec<PatPatServerConfig> CODEC = RecordCodecBuilder.create(inst -> inst.group(
			option("debug", false, Codec.BOOL, PatPatServerConfig::isDebugModeEnabled),
			option("version", Version.SERVER_CONFIG_VERSION, Version.CODEC, PatPatServerConfig::getVersion),
			option("listMode", ListMode.DISABLED, ListMode.CODEC, PatPatServerConfig::getListMode),
			option("rateLimit", PatPatServerRateLimitConfig.getNewInstance(), PatPatServerRateLimitConfig.CODEC, PatPatServerConfig::getRateLimitConfig)
	).apply(inst, PatPatServerConfig::new));

	private static final PatLogger LOGGER = PatPat.LOGGER.extend("Config");
	private static final File CONFIG_FILE = PatPatConfigManager.CONFIG_PATH.resolve(PatPat.MOD_ID + ".json5").toFile();
	private static PatPatServerConfig INSTANCE;

	private boolean debugModeEnabled;
	@Getter
	private Version version;
	@Setter
	private ListMode listMode;
	private PatPatServerRateLimitConfig rateLimitConfig;

	private PatPatServerConfig() {
		throw new IllegalArgumentException();
	}

	public static PatPatServerConfig getInstance() {
		return INSTANCE == null ? reload() : INSTANCE;
	}

	public static PatPatServerConfig reload() {
		return reload((backup) -> {});
	}

	public static PatPatServerConfig reload(Consumer<String> brokenConfigListener) {
		PatPatServerConfig previous = INSTANCE;
		AtomicReference<String> brokenConfig = new AtomicReference<>();
		INSTANCE = ConfigUtils.readConfig(CODEC, CONFIG_FILE, LOGGER, brokenConfig::set);

		String backup = brokenConfig.get();
		if (backup == null) {
			return INSTANCE;
		}
		if (previous != null) {
			INSTANCE = previous;
			if (!backup.equals(CONFIG_FILE.getName())) {
				previous.save();
			}
		}
		brokenConfigListener.accept(backup);
		return INSTANCE;
	}

	public static Supplier<PatPatServerConfig> getNewInstance() {
		return () -> CodecUtils.parseNewInstanceHacky(CODEC);
	}

	public void saveAsync() {
		CompletableFuture.runAsync(this::save);
	}

	public void save() {
		ConfigUtils.saveConfig(this, CODEC, CONFIG_FILE, LOGGER);
	}
}
