package dev.atomvyn.atomplus.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.slf4j.LoggerFactory;
//? if >= 1.21.11 && < 26.2
/*import dev.atomvyn.atomplus.compat.Mods;*/
//? if >= 1.21.11 {
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import dev.atomvyn.atomplus.early.EarlyVulkan;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
//?}
//? if >= 26.2 {
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.PreferredGraphicsApi;
//?} else if >= 1.21.11 {
/*import dev.atomvyn.atomplus.vulkan.GraphicsApi;
import dev.atomvyn.atomplus.vulkan.VulkanActive;
*///?}

public final class VulkanPrompt {
    //? if >= 1.21.11
    private static final Identifier IMAGE = Identifier.fromNamespaceAndPath("atomplus", "textures/gui/vulkan_prompt.png");

    private static boolean pending;
    //? if >= 1.21.11 {
    private static @Nullable String backend;
    private static @Nullable String loadPreference;
    private static @Nullable String switchedTo;
    private static boolean changed;
    //?}
    //? if >= 1.21.11 && < 26.2
    /*private static boolean vulkanModNoticed;*/

    private VulkanPrompt() {
    }

    public static final class Notice extends AlertScreen {
        public static final int MAX_WIDTH = 320;

        private Notice(Runnable callback) {
            super(callback, Component.translatable("atomplus.vulkanModNotice.title"), Component.translatable("atomplus.vulkanModNotice"), CommonComponents.GUI_OK, true);
        }
    }

    public static void tick(Minecraft mc) {
        // Only versions with AtomPlus's Vulkan backport and published VulkanMod releases
        //? if >= 1.21.11 && < 26.2 {
        /*if (Mods.VULKANMOD) {
            if (!vulkanModNoticed && mc.player != null && mc.screen == null) {
                vulkanModNoticed = true;
                mc.setScreen(new Notice(() -> mc.setScreen(null)));
            }
            return;
        }
        *///?}
        //? if >= 1.21.11 {
        // AtomPlus: no popup when the graphics backend changed, just remember it
        if (switchedTo != null) {
            switchedTo = null;
            recordBackend(backend);
            return;
        }
        if (!pending || mc.player == null || mc/*? if >= 26.2 {*/.gui.screen()/*?} else {*//*.screen*//*?}*/ != null)
            return;
        pending = false;
        //? if >= 26.2 {
        boolean active = "Vulkan".equalsIgnoreCase(RenderSystem.getDevice().getDeviceInfo().backendName());
        String key = "atomplus.vulkanPrompt.message";
        //?} else {
        /*boolean active = VulkanActive.active;
        String key = "atomplus.vulkanPrompt.message.backport";
        *///?}
        if (!active && !VulkanAvailability.available())
            return;
        writeMarker(markers());
        if (active)
            return;
        // AtomPlus: no popup; Vulkan works on this PC, so pick it silently (applies from the next game start)
        //? if >= 26.2 {
        mc.options.preferredGraphicsBackend().set(PreferredGraphicsApi.VULKAN);
        mc.options.save();
        //?} else {
        /*GraphicsApi.OPTION.set(GraphicsApi.VULKAN);
        *///?}
        LoggerFactory.getLogger("atomplus").info("Vulkan is available; graphics backend set to Vulkan for the next start ({})", key);
        //?}
    }

    //? if >= 1.21.11 {
    public static void loadFinished(boolean vulkan, String preference) {
        if (backend != null)
            return;
        backend = vulkan ? "vulkan" : "opengl";
        loadPreference = preference;
        if (EarlyVulkan.openGlOnce)
            return;
        Path file = backendFile();
        String expected;
        try {
            expected = Files.exists(file) ? Files.readString(file).strip() : null;
        } catch (IOException e) {
            return;
        }
        String requested = requestedBackend(preference);
        String previous = expected != null && expected.startsWith("any:") ? expected.substring("any:".length()) : null;
        boolean unknown = expected == null || expected.equals("any") || previous != null;
        boolean switched = unknown
                ? (EarlyVulkan.backendChanged || (requested != null && !requested.equals(backend))) && !backend.equals(previous)
                : !expected.equals(backend);
        if (!switched)
            recordBackend(backend);
        else {
            switchedTo = backend;
            if (unknown)
                recordBackend(vulkan ? "opengl" : "vulkan");
        }
    }

    private static void recordBackend(String value) {
        Path file = backendFile();
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, value);
        } catch (IOException ignored) {
        }
    }

    public static void saved(String preference) {
        if (backend == null || !changed && preference.equals(loadPreference))
            return;
        changed = true;
        switchedTo = null;
        String requested = requestedBackend(preference);
        recordBackend(requested != null ? requested : "any:" + backend);
    }

    private static @Nullable String requestedBackend(String preference) {
        String value = preference.toLowerCase(Locale.ROOT);
        //? if >= 26.4 {
        if (value.equals("default"))
            return "vulkan";
        //?} else if >= 26.2 {
        /*if (value.equals("default"))
            return "opengl";
        *///?}
        return value.equals("vulkan") || value.equals("opengl") ? value : null;
    }

    private static Path backendFile() {
        return FabricLoader.getInstance().getGameDir().resolve("atomplus").resolve("expected-backend");
    }

    // Called from Minecraft.<init> before the window exists, the only point where probing Vulkan is safe
    public static void probeAtStartup() {
        //? if < 26.2
        /*if (Mods.VULKANMOD) return;*/
        if (!Boolean.TRUE.equals(EarlyVulkan.vulkanEligible()))
            return;
        List<Path> markers = markers();
        if (markers.stream().anyMatch(Files::exists) || EarlyVulkan.switched())
            return;
        // Java can't catch a native crash in the probe; the marker left behind keeps it from repeating every launch
        Path guard = writeMarker(markers);
        VulkanAvailability.probe();
        pending = true;
        if (guard != null) {
            try {
                Files.delete(guard);
            } catch (IOException ignored) {
            }
        }
    }

    private static @Nullable Path writeMarker(List<Path> markers) {
        for (Path marker : markers) {
            try {
                Files.createDirectories(marker.getParent());
                Files.writeString(marker, "");
                return marker;
            } catch (IOException ignored) {
            }
        }
        return null;
    }

    private static List<Path> markers() {
        Path local = FabricLoader.getInstance().getGameDir().resolve("atomplus").resolve("vulkan-prompt");
        try {
            String home = System.getProperty("user.home");
            String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
            Path dir;
            if (os.startsWith("windows")) {
                String appData = System.getenv("APPDATA");
                dir = Path.of(appData != null ? appData : home, "AtomPlus");
            } else if (os.startsWith("mac")) {
                dir = Path.of(home, "Library", "Application Support", "AtomPlus");
            } else {
                String xdg = System.getenv("XDG_CONFIG_HOME");
                dir = (xdg != null && !xdg.isBlank() ? Path.of(xdg) : Path.of(home, ".config")).resolve("atomplus");
            }
            return List.of(dir.resolve("vulkan-prompt"), local);
        } catch (RuntimeException e) {
            return List.of(local);
        }
    }
    //?}
}
