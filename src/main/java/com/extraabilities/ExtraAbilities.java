package com.extraabilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.resources.Identifier;

public final class ExtraAbilities {
	public static final String MOD_ID = "extraabilities";
	public static final String NAME = "ExtraAbilities";
	public static final String VERSION = "1.0.0";
	public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

	public static final String BACKGROUND_URL = "https://files.catbox.moe/eg1z53.png";
	public static final String PACK_URL = "https://files.catbox.moe/9srj73.zip";
	public static final String PACK_SHA256 = "a136d9101a4748558587980dace3cd7447b758fb72c4684d15fb805d0a812dac";
	public static final String PACK_FILE_NAME = "ExtraAbilities.zip";

	private ExtraAbilities() {
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
