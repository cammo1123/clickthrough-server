import dev.kikugie.stonecutter.build.StonecutterBuildExtension

plugins {
	`java-library`
}

val stonecutter = the<StonecutterBuildExtension>()
val baseName = providers.gradleProperty("base_name").get()

base {
	archivesName = "$baseName-${stonecutter.branch.id}"
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
	withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
	options.release = 25
}

tasks.withType<AbstractArchiveTask>().configureEach {
	archiveVersion = "${project.version}-${stonecutter.current.project}"
}
