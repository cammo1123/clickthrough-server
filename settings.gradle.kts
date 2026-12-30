pluginManagement {
	includeBuild("build-logic")
	repositories {
		mavenCentral()
		gradlePluginPortal()
		maven("https://maven.fabricmc.net/") { name = "Fabric" }
		maven("https://maven.neoforged.net/releases/") { name = "NeoForged" }
		maven("https://maven.kikugie.dev/releases") { name = "KikuGie" }
	}
}

plugins {
	id("dev.kikugie.stonecutter") version "0.10.2"
	id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "clickthrough-server"

stonecutter {
	create(rootProject) {
		val minecraft = mapOf(
			"26.2" to "26.2",
			"26.3" to "26.3",
			"26.4" to "26.4.1",
		)

		branch("common") { versions(minecraft) }
		branch("fabric") { versions(minecraft) }
		branch("neoforge") { versions(minecraft) }
		branch("quilt") { versions(minecraft) }

		vcsVersion = "26.4"
	}
}
