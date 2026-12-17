package dev.atomvyn.atomplus.test

import net.fabricmc.api.EnvType
import net.fabricmc.loader.impl.launch.knot.Knot
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit

class LunarGuardIntegrationTest {
    @Test
    fun guardAlreadyLoadedBeforeMixinPreparation(@TempDir game: Path) {
        val output = launch(game, "CancelGuard")
        assertTrue(output.lineSequence().any {
            it.contains("MixinTargetAlreadyLoadedException") && it.contains("CancelGuard") &&
                it.contains("dev.atomvyn.atomplus.early.LunarGuard")
        }, output)
    }

    @Test
    fun rejectsMixinCancellingClientInit(@TempDir game: Path) {
        val output = launch(game, "CancelClient")
        assertTrue(output.contains("AtomPlus does not allow mixins targeting its startup checks (dev.atomvyn.atomplus.client.AtomPlusClient)"), output)
    }

    private fun launch(game: Path, mixin: String): String {
        val mods = Files.createDirectory(game.resolve("mods"))
        Files.copy(Path.of(System.getProperty("atomplus.bypassMods"), "$mixin.jar"), mods.resolve("bypass-test.jar"))
        val log = game.resolve("launch.log")
        val args = System.getProperty("atomplus.testArgs")
        val process = ProcessBuilder(
            Path.of(System.getProperty("java.home"), "bin", "java").toString(),
            "@$args", "-Dfabric.development=true", "-Dfabric.unitTest=true",
            "-Dfabric.classPathGroups=" + System.getProperty("fabric.classPathGroups"),
            GuardLaunch::class.java.name
        ).directory(game.toFile()).redirectErrorStream(true).redirectOutput(log.toFile()).start()
        try {
            assertTrue(process.waitFor(90, TimeUnit.SECONDS), "Fabric startup timed out")
            val output = Files.readString(log)
            assertNotEquals(0, process.exitValue(), output)
            assertFalse(output.contains("BYPASS_EXECUTED"), output)
            return output
        } finally {
            process.destroyForcibly()
        }
    }
}

object GuardLaunch {
    @JvmStatic
    fun main(args: Array<String>) {
        Knot(EnvType.CLIENT).init(emptyArray())
    }
}
