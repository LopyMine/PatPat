package net.lopymine.patpat.common.config.migrate;

import com.google.gson.*;
import com.google.gson.stream.JsonReader;
import lombok.*;

import net.lopymine.patpat.common.config.PatPatConfigManager;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import net.lopymine.patpat.logger.PatLogger;

@Getter
@Setter
public abstract class AbstractConfigMigrateHandler implements MigrateHandler {

	protected static final Gson GSON = new Gson();

	private final PatLogger logger;
	private String migrateFileName;
	private String migrateVersion;
	private Path configFolder;

	private boolean shouldSave = true;

	protected AbstractConfigMigrateHandler(String migrateFileName, String migrateVersion, PatLogger logger) {
		this.migrateFileName = migrateFileName;
		this.migrateVersion = migrateVersion;
		this.logger = logger;
	}

	protected abstract boolean needToMigrateFile() throws IOException;

	protected abstract boolean migrateFile() throws IOException;

	protected JsonObject readMigrateFile() throws IOException {
		try (JsonReader reader = new JsonReader(new FileReader(this.getMigrateFile().toFile(), StandardCharsets.UTF_8))) {
			JsonObject object = GSON.fromJson(reader, JsonObject.class);
			if (object == null) {
				throw new JsonParseException("Config is empty");
			}
			return object;
		}
	}

	protected String getBackupFileName() {
		return this.getMigrateFileName() + ".bkp";
	}

	public Path getConfigFolder() {
		return this.configFolder == null ? PatPatConfigManager.CONFIG_PATH : this.configFolder;
	}

	@Override
	public boolean needMigrate() {
		File file = this.getMigrateFile().toFile();
		if (!file.exists()) {
			return false;
		}
		try {
			return this.needToMigrateFile();
		} catch (Exception e) {
			this.getLogger().error("Failed to read \"%s\" to check migration from version %s, skipping it".formatted(this.getMigrateFileName(), this.getMigrateVersion()), e);
			return false;
		}
	}

	@Override
	public boolean migrate() {
		File file = this.getMigrateFile().toFile();
		if (!file.exists()) {
			return false;
		}
		if (!this.createBackup()) {
			return false;
		}
		try {
			return this.migrateFile();
		} catch (Exception e) {
			this.getLogger().error("Failed to migrate \"%s\" from version %s".formatted(this.getMigrateFileName(), this.getMigrateVersion()), e);
			return false;
		}
	}

	protected boolean createBackup() {
		try {
			Files.copy(this.getMigrateFile(), this.getBackupFile(), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			this.getLogger().error("Failed to create old config backup!", e);
			return false;
		}
		return true;
	}

	protected Path getMigrateFile() {
		return this.getConfigFolder().resolve(this.getMigrateFileName());
	}

	protected Path getBackupFile() {
		return this.getConfigFolder().resolve(this.getBackupFileName());
	}

}
