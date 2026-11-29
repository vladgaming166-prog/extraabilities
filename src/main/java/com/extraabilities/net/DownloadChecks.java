package com.extraabilities.net;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class DownloadChecks {
	private static final byte[] PNG_SIGNATURE = new byte[] {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};

	private DownloadChecks() {
	}

	public static String sha256(Path path) throws IOException {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			try (InputStream input = Files.newInputStream(path)) {
				byte[] buffer = new byte[8192];
				int read;
				while ((read = input.read(buffer)) >= 0) {
					digest.update(buffer, 0, read);
				}
			}
			return toHex(digest.digest());
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256 is unavailable", exception);
		}
	}

	public static boolean sameHash(String actual, String expected) {
		return actual != null && expected != null && actual.equalsIgnoreCase(expected);
	}

	public static void requireResourcePack(Path path) throws IOException {
		if (!Files.isRegularFile(path) || Files.size(path) < 64) {
			throw new IOException("Resource pack is missing or empty");
		}
		try (ZipFile zip = new ZipFile(path.toFile())) {
			if (zip.size() == 0) {
				throw new IOException("Resource pack archive has no entries");
			}
			ZipEntry meta = zip.getEntry("pack.mcmeta");
			if (meta == null) {
				throw new IOException("Resource pack is missing pack.mcmeta");
			}
			byte[] bytes;
			try (InputStream input = zip.getInputStream(meta)) {
				bytes = input.readNBytes(4096);
			}
			String text = new String(bytes, java.nio.charset.StandardCharsets.UTF_8);
			if (!text.contains("\"pack\"")) {
				throw new IOException("pack.mcmeta is not a Minecraft resource pack");
			}
		}
	}

	public static boolean isPng(Path path) {
		try {
			if (!Files.isRegularFile(path) || Files.size(path) < 32) {
				return false;
			}
			byte[] header = new byte[24];
			try (InputStream input = Files.newInputStream(path)) {
				if (input.readNBytes(header, 0, header.length) != header.length) {
					return false;
				}
			}
			for (int i = 0; i < PNG_SIGNATURE.length; i++) {
				if (header[i] != PNG_SIGNATURE[i]) {
					return false;
				}
			}
			return header[12] == 'I' && header[13] == 'H' && header[14] == 'D' && header[15] == 'R';
		} catch (IOException exception) {
			return false;
		}
	}

	private static String toHex(byte[] bytes) {
		StringBuilder builder = new StringBuilder(bytes.length * 2);
		for (byte value : bytes) {
			builder.append(String.format(Locale.ROOT, "%02x", value));
		}
		return builder.toString();
	}
}
