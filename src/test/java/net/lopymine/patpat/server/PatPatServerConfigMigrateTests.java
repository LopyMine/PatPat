
package net.lopymine.patpat.server;

//? >=1.19.4 && fabric{

import net.lopymine.patpat.server.config.PatPatServerConfig;
import net.lopymine.patpat.server.config.migrate.*;
import net.lopymine.patpat.util.PathUtils;
import net.lopymine.patpat.PatPat;
import net.lopymine.patpat.utils.ConfigUtils;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;

import net.lopymine.patpat.client.config.resourcepack.ListMode;
import net.lopymine.patpat.server.config.list.PatPatServerPlayerListConfig;

import java.io.*;
import java.nio.file.*;
import java.util.*;

class PatPatServerConfigMigrateTests {

	@Nested
	class V0 {

		private Path getConfigFolder() {
			return PathUtils.getResource("server/");
		}

		@Test
		void test1() {
			File file = this.getConfigFolder().resolve("test_1.json5").toFile();
			Assertions.assertTrue(file.exists());

			PatPatServerConfig config = PatPatServerConfig.getNewInstance().get();
			config.setListMode(ListMode.DISABLED);
			PatPatServerPlayerListConfig listConfig = new PatPatServerPlayerListConfig();

			PatPatServerConfigMigrateVersion0 migrator = new PatPatServerConfigMigrateVersion0();
			migrator.setConfigFolder(this.getConfigFolder());
			migrator.setMigrateFileName(file.getName());
			migrator.setConfig(config);
			migrator.setListConfig(listConfig);
			migrator.setShouldSave(false);

			PatPatServerConfigMigrateManager migrateManager = new PatPatServerConfigMigrateManager(config, migrator);
			migrateManager.migrate();

			Assertions.assertEquals(ListMode.BLACKLIST, config.getListMode());
			Assertions.assertTrue(listConfig.contains(UUID.fromString("65adfaa1-0196-053e-07ea-1260729a2e34")));
			Assertions.assertTrue(listConfig.contains(UUID.fromString("a4369612-0487-0038-0339-1f1073297c22")));
		}

		@Test
		void test2() {
			File file = this.getConfigFolder().resolve("test_2.json5").toFile();
			Assertions.assertTrue(file.exists());

			PatPatServerConfig config = PatPatServerConfig.getNewInstance().get();
			config.setListMode(ListMode.DISABLED);
			PatPatServerPlayerListConfig listConfig = new PatPatServerPlayerListConfig();
			listConfig.getValues().put(UUID.randomUUID(), "NotLopyMine");

			PatPatServerConfigMigrateVersion0 migrator = new PatPatServerConfigMigrateVersion0();
			migrator.setConfigFolder(this.getConfigFolder());
			migrator.setMigrateFileName(file.getName());
			migrator.setConfig(config);
			migrator.setListConfig(listConfig);
			migrator.setShouldSave(false);

			PatPatServerConfigMigrateManager migrateManager = new PatPatServerConfigMigrateManager(config, migrator);
			migrateManager.migrate();

			Assertions.assertEquals(ListMode.WHITELIST, config.getListMode());
			Assertions.assertTrue(listConfig.getValues().isEmpty());
		}
	}

	@Nested
	class Broken {

		@TempDir
		Path folder;

		@Test
		void testZeroBytes() throws IOException {
			this.checkRecovery(new byte[256]);
		}

		@Test
		void testEmpty() throws IOException {
			this.checkRecovery(new byte[0]);
		}

		@Test
		void testTruncated() throws IOException {
			this.checkRecovery("{\"version\": \"1.0".getBytes());
		}

		private void checkRecovery(byte[] content) throws IOException {
			Path file = this.folder.resolve("patpat.json5");
			Path backup = this.folder.resolve("patpat.json5.bkp");
			Files.write(file, content);

			PatPatServerConfig config = PatPatServerConfig.getNewInstance().get();
			PatPatServerConfigMigrateVersion0 migrator = new PatPatServerConfigMigrateVersion0();
			migrator.setConfigFolder(this.folder);
			new PatPatServerConfigMigrateManager(config, migrator).migrate();

			Assertions.assertArrayEquals(content, Files.readAllBytes(file));
			Assertions.assertFalse(Files.exists(backup));

			List<String> backups = new ArrayList<>();
			Assertions.assertNotNull(ConfigUtils.readConfig(PatPatServerConfig.CODEC, file.toFile(), PatPat.LOGGER, backups::add));
			Assertions.assertEquals(List.of("patpat.json5.bkp"), backups);
			Assertions.assertArrayEquals(content, Files.readAllBytes(backup));
			Assertions.assertTrue(Files.size(file) > 0L);

			Assertions.assertNotNull(ConfigUtils.readConfig(PatPatServerConfig.CODEC, file.toFile(), PatPat.LOGGER, backups::add));
			Assertions.assertEquals(1, backups.size());
			Assertions.assertFalse(Files.exists(this.folder.resolve("patpat.json5-1.bkp")));
		}
	}

	@Nested
	class Saving {

		@TempDir
		Path folder;

		@Test
		void testSaveReplacesFile() throws IOException {
			Path file = this.folder.resolve("patpat.json5");
			Files.writeString(file, "old content that is longer than the new one ".repeat(200));

			PatPatServerConfig config = PatPatServerConfig.getNewInstance().get();
			config.setListMode(ListMode.WHITELIST);
			ConfigUtils.saveConfig(config, PatPatServerConfig.CODEC, file.toFile(), PatPat.LOGGER);

			Assertions.assertEquals(ListMode.WHITELIST, ConfigUtils.readConfig(PatPatServerConfig.CODEC, file.toFile(), PatPat.LOGGER).getListMode());
			try (var files = Files.list(this.folder)) {
				Assertions.assertEquals(List.of(file), files.toList());
			}
		}

		@Test
		void testInterruptedSaveKeepsOldFile() throws IOException {
			Path file = this.folder.resolve("patpat.json5");
			PatPatServerConfig config = PatPatServerConfig.getNewInstance().get();
			config.setListMode(ListMode.BLACKLIST);
			ConfigUtils.saveConfig(config, PatPatServerConfig.CODEC, file.toFile(), PatPat.LOGGER);
			Files.write(this.folder.resolve("patpat.json5.tmp"), new byte[64]);

			Assertions.assertEquals(ListMode.BLACKLIST, ConfigUtils.readConfig(PatPatServerConfig.CODEC, file.toFile(), PatPat.LOGGER).getListMode());

			config.setListMode(ListMode.WHITELIST);
			ConfigUtils.saveConfig(config, PatPatServerConfig.CODEC, file.toFile(), PatPat.LOGGER);
			Assertions.assertEquals(ListMode.WHITELIST, ConfigUtils.readConfig(PatPatServerConfig.CODEC, file.toFile(), PatPat.LOGGER).getListMode());
			Assertions.assertFalse(Files.exists(this.folder.resolve("patpat.json5.tmp")));
		}
	}
}
//?}
