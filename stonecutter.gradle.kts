plugins {
	alias(libs.plugins.changelog)
}

stonecutter active "26.4"

changelog {
	groups.empty()
	repositoryUrl = "https://github.com/cammo1123/clickthrough-server"
}

stonecutter tasks {
	// Modrinth lists files by upload time, so newer Minecraft versions go last.
	order("publishModrinth", filter = { branch.id != "common" })
}
