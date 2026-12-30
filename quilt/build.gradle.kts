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
	// Quilt Loader needs these at runtime but does not declare them in its POM.
	runtimeOnly(libs.quilt.config)
	runtimeOnly(libs.quilt.json5)
}

tasks.named<Sync>("prepareGametest") {
	from(tasks.jar) {
		into("mods")
	}
}

// Loom's run configurations only launch Fabric Loader.
tasks.register<JavaExec>("runGametest") {
	group = "verification"
	description = "Runs the game tests on Quilt."
	mainClass = "org.quiltmc.loader.impl.launch.knot.KnotServer"
	classpath = configurations.runtimeClasspath.get().filter { !it.name.startsWith("fabric-loader-") }
	workingDir(layout.buildDirectory.dir("gametest"))
	systemProperty("clickthrough.gametest.packs", rootProject.file("common/src/gametest"))
}
