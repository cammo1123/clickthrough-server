import org.gradle.api.services.BuildService
import org.gradle.api.services.BuildServiceParameters

/** Each game test runs a full Minecraft server, which is too heavy to do for every target at once. */
abstract class GametestSlots : BuildService<BuildServiceParameters.None>
