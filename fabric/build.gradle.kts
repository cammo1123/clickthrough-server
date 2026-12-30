plugins {
	id("clickthrough.loader-conventions")
	alias(libs.plugins.fabric.loom)
}

dependencies {
	minecraft("com.mojang:minecraft:${sc.current.version}")
	implementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
	implementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")
}

loom {
	runs {
		create("gametest") {
			server()
			runDir = "build/gametest"
			property("fabric-api.gametest")
		}
	}
}

publishMods {
	modrinth {
		requires("fabric-api")
	}
}
