package com.extraabilities.client.optimize;

import net.fabricmc.loader.api.FabricLoader;

public final class ModCompatibility {
	public static final String[] OPTIONAL = {
		"sodium",
		"lithium",
		"ferritecore",
		"immediatelyfast",
		"entityculling",
		"moreculling",
		"enhancedblockentities",
		"modernfix"
	};

	private ModCompatibility() {
	}

	public static boolean loaded(String id) {
		return FabricLoader.getInstance().isModLoaded(id);
	}
}
