package dev.cammo1123.clickthrough.gametest;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;

public final class Protection {
	public static final Set<BlockPos> SPAWN = new HashSet<>();
	public static final Set<BlockPos> CLAIMED = new HashSet<>();

	private Protection() {
	}
}
