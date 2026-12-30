plugins {
	id("clickthrough.loader-conventions")
	alias(libs.plugins.moddevgradle)
}

neoForge {
	version = sc.properties["deps.neoforge"]

	runs {
		register("client") { client() }
		register("server") { server() }
		register("gametest") {
			type = "gameTestServer"
			gameDirectory = layout.buildDirectory.dir("gametest")
		}
	}

	mods {
		register("clickthrough_server") {
			sourceSet(sourceSets.main.get())
		}
	}
}
