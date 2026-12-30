import dev.kikugie.stonecutter.build.StonecutterBuildExtension

plugins {
	id("clickthrough.java-conventions")
	id("me.modmuss50.mod-publish-plugin")
}

val stonecutter = the<StonecutterBuildExtension>()
val loader = stonecutter.branch.id
val minecraft = stonecutter.current.project
val baseName = providers.gradleProperty("base_name").get()
val obfuscated = stonecutter.current.parsed < "26.1"
val releaseLine = minecraft.removePrefix("1.")
val (major, minor) = releaseLine.split(".").map(String::toInt)
val nextReleaseLine = "$major.${minor + 1}"

val minecraftRange = when {
	loader == "neoforge" -> if (obfuscated) "[$minecraft]" else "[$minecraft,$nextReleaseLine)"
	else -> if (obfuscated) minecraft else "~$minecraft"
}
val loaderRange = when (loader) {
	// Maven orders 26.4.0.0-beta before 26.4, so the lower bound has to name the beta.
	"neoforge" -> "[$releaseLine.0${if (obfuscated) "" else ".0"}-beta,$nextReleaseLine)"
	else -> ">=${stonecutter.properties["deps.${loader}_loader"]}"
}

val commonPath = stonecutter.node.sibling("common")!!.hierarchy.toString()

val commonClasses = configurations.create("commonClasses") {
	isCanBeConsumed = false
	isTransitive = false
	attributes {
		attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
		attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
	}
}
val commonSources = configurations.create("commonSources") {
	isCanBeConsumed = false
	isTransitive = false
	attributes {
		attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.DOCUMENTATION))
		attribute(DocsType.DOCS_TYPE_ATTRIBUTE, objects.named(DocsType.SOURCES))
	}
}
val gametestMod = configurations.create("gametestMod") {
	isCanBeConsumed = false
	isTransitive = false
	attributes {
		attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
		attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, objects.named(LibraryElements.JAR))
	}
}

dependencies {
	compileOnly(project(commonPath))
	gametestMod(project(commonPath)) {
		capabilities { requireFeature("gametest") }
	}
	commonClasses(project(commonPath))
	commonSources(project(commonPath))
}

fun CopySpec.bundle(configuration: Configuration) {
	from(configuration.elements.map { files -> files.map { zipTree(it) } }) {
		exclude("META-INF/MANIFEST.MF")
	}
}

val unpackCommon = tasks.register<Sync>("unpackCommon") {
	bundle(commonClasses)
	into(layout.buildDirectory.dir("common"))
}

// NeoForge only links the common classes to Minecraft when they are part of the mod itself.
sourceSets.main {
	output.dir(unpackCommon)
}

tasks.jar {
	from(rootProject.file("LICENSE")) {
		rename { "${it}_$baseName" }
	}
}

tasks.named<Jar>("sourcesJar") {
	bundle(commonSources)
}

tasks.processResources {
	val metadata = mapOf(
		"version" to project.version.toString(),
		"group" to providers.gradleProperty("maven_group").get(),
		"minecraft_range" to minecraftRange,
		"loader_range" to loaderRange,
	)
	inputs.properties(metadata)
	filesMatching(listOf("fabric.mod.json", "quilt.mod.json", "META-INF/neoforge.mods.toml")) {
		expand(metadata)
	}
}

val prepareGametest = tasks.register<Sync>("prepareGametest") {
	from(rootProject.file("common/src/gametest/config")) {
		into("config/clickthrough-server")
	}
	// Obfuscated Fabric versions need the test mod remapped, so their build script adds it.
	if (loader != "fabric" || !obfuscated) {
		from(gametestMod) {
			into("mods")
		}
	}
	into(layout.buildDirectory.dir("gametest"))
}

val gametestSlots = gradle.sharedServices.registerIfAbsent("gametestSlots", GametestSlots::class) {
	maxParallelUsages = 2
}

tasks.named { it == "runGametest" }.configureEach {
	dependsOn(prepareGametest)
	usesService(gametestSlots)

	val log = layout.buildDirectory.file("gametest/logs/latest.log")
	val tests = rootProject.fileTree("common/src/gametest/resources/data/clickthrough_test/test_instance")
	// The exit code is also 0 when the server fails to start or finds no tests.
	doLast {
		val passed = Regex("All (\\d+) required tests passed").find(log.get().asFile.readText())
		val count = passed?.groupValues?.get(1)?.toInt() ?: 0
		check(count >= tests.files.size) { "Expected ${tests.files.size} passing game tests, found $count" }
	}
}

tasks.check {
	dependsOn("runGametest")
}

val collectJars = tasks.register<Copy>("collectJars") {
	group = "build"
	description = "Copies the mod jar into the root build/libs/<mod version> directory."
	from(publishMods.file)
	into(rootProject.layout.buildDirectory.dir("libs/${project.version}"))
}

tasks.build {
	dependsOn(collectJars)
}

publishMods {
	val modVersion = project.version.toString()
	val token = providers.environmentVariable("MODRINTH_TOKEN")

	file = tasks.jar.flatMap { it.archiveFile }
	version = "v$modVersion"
	displayName = "${rootProject.name} v$modVersion ($loader $minecraft)"
	changelog = providers.environmentVariable("CHANGELOG").orElse("")
	type = when {
		"alpha" in modVersion -> ALPHA
		"beta" in modVersion -> BETA
		else -> STABLE
	}
	modLoaders.add(loader)
	dryRun = !token.isPresent

	modrinth {
		accessToken = token
		projectId = providers.environmentVariable("MODRINTH_PROJECT_ID")
		featured = true
		minecraftVersions.addAll(stonecutter.properties.raw("minecraft.releases").asList().map { it.toString() })
	}
}
