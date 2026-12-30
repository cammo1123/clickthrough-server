plugins {
	id("clickthrough.loader-conventions")
	alias(libs.plugins.moddevgradle)
}

neoForge {
	version = sc.properties["deps.neoforge"]

	runs {
		register("client") { client() }
		register("server") { server() }
	}

	mods {
		register("clickthrough_server") {
			sourceSet(sourceSets.main.get())
		}
	}
}
