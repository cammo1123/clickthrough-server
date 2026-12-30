plugins {
	id("clickthrough.loader-conventions")
	alias(libs.plugins.fabric.loom)
}

repositories {
	maven("https://maven.quiltmc.org/repository/release/") { name = "Quilt" }
}

dependencies {
	minecraft("com.mojang:minecraft:${sc.current.version}")
	implementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
	implementation("org.quiltmc:quilt-loader:${sc.properties["deps.quilt_loader"]}")
}
