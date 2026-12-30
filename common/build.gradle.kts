plugins {
	id("clickthrough.java-conventions")
	alias(libs.plugins.fabric.loom)
}

val gametest = sourceSets.create("gametest") {
	compileClasspath += sourceSets.main.get().compileClasspath
}

java {
	registerFeature("gametest") {
		usingSourceSet(gametest)
	}
}

dependencies {
	minecraft("com.mojang:minecraft:${sc.current.version}")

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
