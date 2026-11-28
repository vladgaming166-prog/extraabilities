package com.extraabilities.client.hud;

import java.lang.management.ManagementFactory;

import com.sun.management.OperatingSystemMXBean;

public final class PerformanceMonitor {
	private static double processCpu = -1.0;
	private static long usedRam;
	private static long maxRam;

	private PerformanceMonitor() {
	}

	public static void sample() {
		Runtime runtime = Runtime.getRuntime();
		maxRam = runtime.maxMemory();
		usedRam = runtime.totalMemory() - runtime.freeMemory();
		java.lang.management.OperatingSystemMXBean bean = ManagementFactory.getOperatingSystemMXBean();
		if (bean instanceof OperatingSystemMXBean system) {
			processCpu = system.getProcessCpuLoad();
		}
	}

	public static String cpu() {
		if (processCpu < 0.0) {
			return "n/a";
		}
		return Math.round(processCpu * 100.0) + "%";
	}

	public static String ram() {
		return (usedRam / (1024 * 1024)) + " / " + (maxRam / (1024 * 1024)) + " MB";
	}
}
