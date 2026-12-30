package dev.cammo1123.clickthrough.gametest;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.minecraft.gametest.Main;

/** Quilt has no game test support of its own, so this swaps the dedicated server for the vanilla test server. */
public final class QuiltGameTestLauncher implements DedicatedServerModInitializer {
	@Override
	public void onInitializeServer() {
		try {
			Main.main(new String[] {"--packs", System.getProperty("clickthrough.gametest.packs")});
			Thread.currentThread().join();
		} catch (Exception e) {
			throw new IllegalStateException("Failed to run the game tests", e);
		}
	}
}
