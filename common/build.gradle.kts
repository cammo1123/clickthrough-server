plugins {
	id("clickthrough.java-conventions")
	alias(libs.plugins.moddevgradle)
}

val gametest = sourceSets.create("gametest") {
	if (sc.current.parsed < "26.1") {
		java.exclude("**/QuiltGameTestLauncher.java")
	}
	if (sc.current.parsed < "1.21.11") {
		resources.exclude("pack.mcmeta")
	}
}

java {
	registerFeature("gametest") {
		usingSourceSet(gametest)
	}
}

repositories {
	maven("https://maven.fabricmc.net/") { name = "Fabric" }
}

neoForge {
	enable {
		neoFormVersion = sc.properties["deps.neoform"]
		enabledSourceSets = sourceSets
	}
}

dependencies {
	"gametestCompileOnly"("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
	"gametestCompileOnly"(libs.sponge.mixin)

	testImplementation(platform(libs.junit.bom))
	testImplementation(libs.junit.jupiter)
	testRuntimeOnly(libs.junit.launcher)
}

tasks.test {
	useJUnitPlatform()
	workingDir(temporaryDir)
}
