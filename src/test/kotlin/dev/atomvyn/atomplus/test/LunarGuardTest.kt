package dev.atomvyn.atomplus.test

import com.llamalad7.mixinextras.utils.MixinInternals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.ResourceLock
import org.junit.jupiter.api.parallel.Resources
import org.objectweb.asm.tree.ClassNode
import dev.atomvyn.atomplus.early.EarlyVulkan
import dev.atomvyn.atomplus.early.LunarGuard
import dev.atomvyn.atomplus.early.LunarMixinCheck
import dev.atomvyn.atomplus.mixin.AtomPlusMixinPlugin
import org.spongepowered.asm.mixin.transformer.ext.ITargetClassContext

class LunarGuardTest {
    private val expectedMessage = "AtomPlus does not support Lunar Client. We either recommend making your own Fabric mod folder via Modrinth / Prism Launcher, or using OneClient."

    @Test
    @ResourceLock(Resources.SYSTEM_PROPERTIES)
    fun adapterRejectsLunarBeforeVulkanSetup() {
        for (key in listOf("ichor.test", "lunar.test", "user.dir")) {
            val previous = System.setProperty(key, "C:\\Users\\private-value\\.lunarclient\\offline")
            try {
                val error = assertThrows(IllegalStateException::class.java) { EarlyVulkan() }
                assertEquals(expectedMessage, error.message)
            } finally {
                if (previous == null) System.clearProperty(key) else System.setProperty(key, previous)
            }
        }
        LunarGuard.check()
    }

    @Test
    fun rejectsLunarMixinsTargetingMinecraft() {
        val check = LunarMixinCheck()
        val targets = listOf("net.minecraft.client.Minecraft")
        for (prefix in listOf("com.moonsworth.lunar", "com.lunarclient")) {
            val error = assertThrows(IllegalStateException::class.java) { check.shouldCancel(targets, "$prefix.mixin.MinecraftMixin") }
            assertEquals(expectedMessage, error.message)
        }
        assertFalse(check.shouldCancel(targets, "example.lunarphases.MinecraftMixin"))
    }

    @Test
    fun rejectsStartupTargetsEvenWithoutLunarMarkers() {
        val plugin = AtomPlusMixinPlugin()
        val extension = MixinInternals.getExtensions().activeExtensions.single {
            it.javaClass.name.endsWith("AtomPlusMixinPlugin\$StartupProtection")
        }
        fun applyTo(target: String) {
            extension.preApply(object : ITargetClassContext {
                override fun getClassInfo() = error("Unused")
                override fun getClassNode() = ClassNode().apply { name = target.replace('.', '/') }
            })
        }
        for (suffix in listOf("early.LunarGuard", "early.LunarMixinCheck", "early.EarlyVulkan", "early.EarlyVulkanPreLaunch",
            "client.AtomPlusClient", "mixin.AtomPlusMixinPlugin", "mixin.AtomPlusMixinPlugin\$StartupProtection")) {
            val target = "dev.atomvyn.atomplus.$suffix"
            assertThrows(IllegalStateException::class.java) { plugin.acceptTargets(emptySet(), setOf(target)) }
            assertThrows(IllegalStateException::class.java) { applyTo(target) }
        }
        val unrelated = "dev.atomvyn.atomplus.client.AtomPlusConfig"
        plugin.acceptTargets(emptySet(), setOf(unrelated))
        applyTo(unrelated)
    }
}
