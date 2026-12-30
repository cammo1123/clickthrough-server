rootProject.name = "build-logic"

dependencyResolutionManagement {
	repositories {
		mavenCentral()
		gradlePluginPortal()
		maven("https://maven.kikugie.dev/releases") { name = "KikuGie" }
	}
	versionCatalogs {
		create("libs") { from(files("../gradle/libs.versions.toml")) }
	}
}
