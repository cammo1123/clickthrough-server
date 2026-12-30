plugins {
	id("clickthrough.java-conventions")
	alias(libs.plugins.fabric.loom)
}

dependencies {
	minecraft("com.mojang:minecraft:${sc.current.version}")
}
