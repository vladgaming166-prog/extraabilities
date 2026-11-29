package com.extraabilities.servers;

import java.util.List;

public final class FixedServers {
	public record Entry(String name, String address, boolean featured) {
	}

	private static final List<Entry> SERVERS = List.of(
		new Entry("TOP #1", "mc.blazemc.ro", true),
		new Entry("Hypixel", "mc.hypixel.net", false),
		new Entry("Fullwin", "fullwin.gg", false),
		new Entry("HoneySMP", "honeysmp.ro", false),
		new Entry("donutsmp", "donutsmp.net", false),
		new Entry("Minemen", "eu.minemen.club", false),
		new Entry("PvP Club", "mcpvp.club", false)
	);

	private FixedServers() {
	}

	public static List<Entry> all() {
		return SERVERS;
	}
}
