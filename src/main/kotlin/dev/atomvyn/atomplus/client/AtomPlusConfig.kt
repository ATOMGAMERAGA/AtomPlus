package dev.atomvyn.atomplus.client

import net.fabricmc.loader.api.FabricLoader

// Edit config/atomplus.json while the game is closed.
object AtomPlusConfig {
    private val file = ConfigFile(FabricLoader.getInstance().configDir.resolve("atomplus.json"), AtomPlusToggles::class.java)

    /** Called before Minecraft starts, since some options are used while its registries are built. */
    @JvmStatic
    fun preload() {
        file.load()
        file.save()
    }

    @JvmStatic
    fun save() = file.save()
}
