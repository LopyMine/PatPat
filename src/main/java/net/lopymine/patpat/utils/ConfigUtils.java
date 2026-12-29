package net.lopymine.patpat.utils;

import com.google.gson.*;

import com.mojang.serialization.*;

import net.lopymine.patpat.*;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.function.Consumer;
import net.lopymine.patpat.logger.PatLogger;

public class ConfigUtils {

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static String generateUniqueBackupName(Path parentDir, String fileName) {
		String backupName = fileName + ".bkp";
		int index = 0;

		while (Files.exists(parentDir.resolve(backupName))) {
			backupName = String.format("%s-%d.bkp", fileName, ++index);
		}

		return backupName;
	}

	private static String createBackup(File file) {
		try {
			Path fileFolder = file.toPath().getParent();
			String filename = file.getName();
			String backupFileName = generateUniqueBackupName(fileFolder, filename);

			Path backupPath = fileFolder.resolve(backupFileName);
			Files.move(file.toPath(), backupPath);
			PatPat.LOGGER.warn("Broken config \"{}\" was moved to \"{}\"", filename, backupFileName);
			return backupFileName;
		} catch (Exception e) {
			PatPat.LOGGER.error("Failed to backup config", e);
			return file.getName();
		}
	}

	private static <A> A create(Codec<A> codec, File location, PatLogger logger) {
		A config = CodecUtils.parseNewInstanceHacky(codec);
		if (location.exists()) {
			logger.error("Invoked create config method, but config already exists!");
			return config;
		}
		try {
			String json = GSON.toJson(codec.encode(config, JsonOps.INSTANCE, JsonOps.INSTANCE.empty())/*? if >=1.20.5 {*/.getOrThrow());/*?} else*///.getOrThrow(false, logger::error));
			write(location, json);
		} catch (Exception e) {
			logger.error("Failed to create config", e);
		}
		return config;
	}

	public static <A> A readConfig(Codec<A> codec, File location, PatLogger logger) {
		return readConfig(codec, location, logger, (backup) -> {});
	}

	public static <A> A readConfig(Codec<A> codec, File location, PatLogger logger, Consumer<String> brokenConfigListener) {
		if (!location.exists()) {
			return ConfigUtils.create(codec, location, logger);
		}
		try (FileReader reader = new FileReader(location, StandardCharsets.UTF_8)) {
			return codec.decode(JsonOps.INSTANCE, /*? <=1.17.1 {*//*new JsonParser().parse(reader)*//*?} else {*/JsonParser.parseReader(reader)/*?}*/)/*? if >=1.20.5 {*/.getOrThrow()/*?} else {*//*.getOrThrow(false, logger::error)*//*?}*/.getFirst();
		} catch (Exception e) {
			logger.error("Failed to read config", e);
			brokenConfigListener.accept(createBackup(location));
		}
		return ConfigUtils.create(codec, location, logger);
	}

	public static <A> void saveConfig(A config, Codec<A> codec, File location, PatLogger logger) {
		logger.debug("Saving config...");
		try {
			String json = GSON.toJson(codec.encode(config, JsonOps.INSTANCE, JsonOps.INSTANCE.empty())/*? if >=1.20.5 {*/.getOrThrow());/*?} else*///.getOrThrow(false, logger::error));
			write(location, json);
		} catch (Exception e) {
			logger.error("Failed to save config:", e);
		}
		logger.debug("Config saved");
	}

	public static synchronized void write(File location, String content) throws IOException {
		Path path = location.toPath();
		if (Files.exists(path)) {
			path = path.toRealPath();
		}
		byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
		Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
		Files.write(temporary, bytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE, StandardOpenOption.SYNC);
		try {
			Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
		} catch (IOException e) {
			Files.write(path, bytes);
			Files.deleteIfExists(temporary);
		}
	}

}
