import dev.kikugie.stonecutter.build.StonecutterBuildExtension

plugins {
	`java-library`
}

val stonecutter = the<StonecutterBuildExtension>()
val javaVersion = if (stonecutter.current.parsed >= "26.1") 25 else 21
val baseName = providers.gradleProperty("base_name").get()

base {
	archivesName = "$baseName-${stonecutter.branch.id}"
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(javaVersion)
	}
	withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
	options.release = javaVersion
}

tasks.withType<AbstractArchiveTask>().configureEach {
	archiveVersion = "${project.version}-${stonecutter.current.project}"
}
