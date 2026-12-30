stonecutter active "26.4"

stonecutter tasks {
	// Modrinth lists files by upload time, so newer Minecraft versions go last.
	order("publishModrinth", filter = { branch.id != "common" })
}
