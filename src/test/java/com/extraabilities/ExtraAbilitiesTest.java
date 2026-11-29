package com.extraabilities;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.extraabilities.config.ClientConfig;
import com.extraabilities.config.Presets;
import com.extraabilities.features.FeatureList;
import com.extraabilities.net.DownloadChecks;
import com.extraabilities.servers.FixedServers;

class ExtraAbilitiesTest {
	@Test
	void serversStayInTheRequiredOrder() {
		var servers = FixedServers.all();
		assertEquals(7, servers.size());
		assertEquals("TOP #1", servers.get(0).name());
		assertEquals("mc.blazemc.ro", servers.get(0).address());
		assertTrue(servers.get(0).featured());
		assertEquals("Hypixel", servers.get(1).name());
		assertEquals("mc.hypixel.net", servers.get(1).address());
		assertEquals("Fullwin", servers.get(2).name());
		assertEquals("fullwin.gg", servers.get(2).address());
		assertEquals("HoneySMP", servers.get(3).name());
		assertEquals("honeysmp.ro", servers.get(3).address());
		assertEquals("donutsmp", servers.get(4).name());
		assertEquals("donutsmp.net", servers.get(4).address());
		assertEquals("Minemen", servers.get(5).name());
		assertEquals("eu.minemen.club", servers.get(5).address());
		assertEquals("PvP Club", servers.get(6).name());
		assertEquals("mcpvp.club", servers.get(6).address());
	}

	@Test
	void presetsStayInsideVanillaLimits(@TempDir Path dir) {
		for (String name : new String[] {"LOW_END", "BALANCED", "HIGH_FPS", "EXTREME", "ULTRA"}) {
			ClientConfig config = new ClientConfig();
			Presets.apply(config, name);
			assertTrue(config.renderDistance >= 2 && config.renderDistance <= 32, name);
			assertTrue(config.simulationDistance >= 5, name);
			assertTrue(config.weatherRadius >= 3, name);
			assertTrue(config.anisotropy >= 1, name);
			assertTrue(config.menuBlur >= 0 && config.menuBlur <= 10, name);
			assertTrue(config.entityDistance >= 0.5, name);
			assertTrue(config.maxFps <= 260, name);
		}
		ClientConfig balanced = new ClientConfig();
		ClientConfig extreme = new ClientConfig();
		ClientConfig ultra = new ClientConfig();
		Presets.apply(balanced, "BALANCED");
		Presets.apply(extreme, "EXTREME");
		Presets.apply(ultra, "ULTRA");
		assertTrue(extreme.renderDistance < balanced.renderDistance);
		assertTrue(ultra.renderDistance < extreme.renderDistance);
		assertTrue(ultra.particleBudget < extreme.particleBudget);
		assertEquals(2, ultra.renderDistance);
		assertEquals(5, ultra.simulationDistance);
		assertEquals("BALANCED", balanced.profile);
		assertEquals("EXTREME", extreme.profile);
		assertEquals("ULTRA", ultra.profile);
		assertFalse(extreme.motionBlur);
	}

	@Test
	void pngAndPackValidation(@TempDir Path dir) throws Exception {
		Path empty = dir.resolve("empty.png");
		Files.write(empty, new byte[0]);
		assertFalse(DownloadChecks.isPng(empty));

		Path png = dir.resolve("real.png");
		byte[] header = new byte[32];
		header[0] = (byte) 0x89;
		header[1] = 0x50;
		header[2] = 0x4E;
		header[3] = 0x47;
		header[4] = 0x0D;
		header[5] = 0x0A;
		header[6] = 0x1A;
		header[7] = 0x0A;
		header[12] = 'I';
		header[13] = 'H';
		header[14] = 'D';
		header[15] = 'R';
		Files.write(png, header);
		assertTrue(DownloadChecks.isPng(png));

		Path bad = dir.resolve("bad.zip");
		Files.writeString(bad, "not a zip");
		assertThrows(Exception.class, () -> DownloadChecks.requireResourcePack(bad));

		Path pack = dir.resolve("pack.zip");
		try (ZipOutputStream zip = new ZipOutputStream(Files.newOutputStream(pack))) {
			zip.putNextEntry(new ZipEntry("pack.mcmeta"));
			zip.write("{\"pack\":{\"description\":\"test\"}}".getBytes(StandardCharsets.UTF_8));
			zip.closeEntry();
		}
		DownloadChecks.requireResourcePack(pack);
		assertEquals(DownloadChecks.sha256(pack), DownloadChecks.sha256(pack));
	}

	@Test
	void extrasMenuHasOverFiftyWorkingFeatures() {
		assertTrue(FeatureList.count() > 50);
		ClientConfig config = new ClientConfig();
		FeatureList.set(config, "fullbright", true);
		assertTrue(FeatureList.get(config, "fullbright"));
		FeatureList.set(config, "cloudsOff", true);
		assertEquals("OFF", config.clouds);
		FeatureList.set(config, "hudFps", false);
		assertFalse(FeatureList.get(config, "hudFps"));
	}
}
