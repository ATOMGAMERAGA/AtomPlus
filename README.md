<img src="src/main/resources/assets/atomplus/icon.png" alt="AtomPlus" width="96">

# AtomPlus 1.0.0

AtomPlus is an unofficial client-side modification of [Polydium](https://github.com/Polyfrost/Polydium) by Polyfrost Inc. This build targets Minecraft Java Edition 26.2 on Fabric.

**[Download AtomPlus 1.0.0 for Fabric 26.2](https://github.com/ATOMGAMERAGA/AtomPlus/releases/download/v1.0.0/atomplus-1.0.0%2B26.2.jar)** · [Release notes](https://github.com/ATOMGAMERAGA/AtomPlus/releases/tag/v1.0.0) · [SHA-256](https://github.com/ATOMGAMERAGA/AtomPlus/releases/download/v1.0.0/SHA256SUMS)

## Changes

- Settings are stored in `config/atomplus.json`. Close Minecraft before editing the file.
- The OneConfig menu, notifications and Right Shift shortcut are removed.
- When the availability check succeeds, the mod can select Vulkan automatically for the next launch without a confirmation dialog.

## Installation

Use Java 25, Fabric Loader, [Fabric API](https://modrinth.com/mod/fabric-api) and [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin) 1.13.13 or later. Sodium 0.9.0 or later is optional. Keep Polydium and VulkanMod out of the same instance.

Put the JAR in the client instance's `mods` folder with its dependencies. Start Minecraft once to create the settings file.

## Build from source

Run the Gradle wrapper from the project root with JDK 25.

```powershell
.\gradlew.bat :26.2-fabric:build
```

The client JAR is written to `versions/26.2-fabric/build/libs/atomplus-1.0.0+26.2.jar`.

## Attribution and distribution

Atom (@atomvyn) maintains AtomPlus. Polyfrost Inc. created Polydium. The upstream code is covered by the [PolyForm Shield License 1.0.0](LICENSE.md), including its noncompetition terms. The [notice](NOTICE.md) describes the changes and the scope of the verbal permission reported by the maintainer. This repository grants no additional redistribution rights.

For a modpack using the original mod, see [Polydium on Modrinth](https://modrinth.com/mod/polydium).
