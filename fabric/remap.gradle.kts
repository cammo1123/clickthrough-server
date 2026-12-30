import net.fabricmc.loom.task.RemapJarTask
import net.fabricmc.loom.task.prod.ServerProductionRunTask

plugins {
	id("clickthrough.loader-conventions")
	alias(libs.plugins.fabric.loom.remap)
}

dependencies {
	minecraft("com.mojang:minecraft:${sc.current.version}")
	mappings(loom.officialMojangMappings())
	modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
	productionRuntimeMods("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
}

val remapGametest = tasks.register<RemapJarTask>("remapGametest") {
	inputFile = layout.file(configurations["gametestMod"].elements.map { it.single().asFile })
	archiveClassifier = "gametest"
	destinationDirectory = layout.buildDirectory.dir("remappedGametest")
}

tasks.named<Sync>("prepareGametest") {
	from(listOf(tasks.remapJar, remapGametest)) {
		into("mods")
	}
}

tasks.register<ServerProductionRunTask>("runGametest") {
	group = "verification"
	description = "Runs the game tests with the released jar on a real Fabric server."
	installerVersion = libs.versions.fabric.installer
	runDir = layout.buildDirectory.dir("gametest")
	jvmArgs.add("-Dfabric-api.gametest")
}

publishMods {
	file = tasks.remapJar.flatMap { it.archiveFile }
	modrinth {
		requires("fabric-api")
	}
}
