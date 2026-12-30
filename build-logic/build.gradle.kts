plugins {
	`kotlin-dsl`
}

dependencies {
	// Provided at runtime by the settings plugin; bundling it would load its classes twice.
	compileOnly(libs.stonecutter)
	implementation(libs.mod.publish.plugin)
}
