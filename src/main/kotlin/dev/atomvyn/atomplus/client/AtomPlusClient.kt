package dev.atomvyn.atomplus.client

import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import dev.atomvyn.atomplus.client.perf.PerfClock
import dev.atomvyn.atomplus.client.perf.gpuprofile.GpuProfileCommand
import dev.atomvyn.atomplus.client.perf.gpuprofile.GpuProfileFlag
import dev.atomvyn.atomplus.early.LunarGuard
//? if >= 1.21.11 && < 26.2
/*import dev.atomvyn.atomplus.vulkan.IrisVulkan*/

class AtomPlusClient : ClientModInitializer {
    override fun onInitializeClient() {
        LunarGuard.check()
        ClientTickEvents.END_CLIENT_TICK.register {
            PerfClock.tick += 1
            VulkanPrompt.tick(it)
        }

        AtomPlusConfig.preload()
        if (GpuProfileFlag.ENABLED) GpuProfileCommand.register()
        //? if >= 1.21.11 && < 26.2
        /*IrisVulkan.init()*/
    }
}
