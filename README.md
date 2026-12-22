<img src="src/main/resources/assets/atomplus/icon.png" alt="AtomPlus" width="96">

# AtomPlus

**Minecraft 26.2 to 26.4.1 · Fabric · Client only**

Developed and maintained by [Atom (@atomvyn)](https://github.com/ATOMGAMERAGA).

AtomPlus raises FPS by cutting the work the client does for every frame: particles, entities, text, GUI items, chunk drawing and the Vulkan backend. Settings live in a single JSON file and there is no in-game menu.

## Download

| Minecraft | File | Sodium |
| --- | --- | --- |
| 26.4, 26.4.1 | [atomplus-1.0.4+26.4.jar](https://github.com/ATOMGAMERAGA/AtomPlus/releases/download/v1.0.4/atomplus-1.0.4%2B26.4.jar) | 0.9.4 or later, required |
| 26.3 | [atomplus-1.0.4+26.3.jar](https://github.com/ATOMGAMERAGA/AtomPlus/releases/download/v1.0.4/atomplus-1.0.4%2B26.3.jar) | 0.9.2 or later, recommended |
| 26.2 | [atomplus-1.0.4+26.2.jar](https://github.com/ATOMGAMERAGA/AtomPlus/releases/download/v1.0.4/atomplus-1.0.4%2B26.2.jar) | 0.9.0 or later, recommended |

[Release notes](https://github.com/ATOMGAMERAGA/AtomPlus/releases/tag/v1.0.4) · [SHA-256](dist/SHA256SUMS)

## Install

1. Use Java 25 and Fabric Loader.
2. Install [Fabric API](https://modrinth.com/mod/fabric-api), [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin) 1.13.13 or later and [Sodium](https://modrinth.com/mod/sodium). Iris is optional: use 1.12 or later on 26.3 and 1.12.5 or later on 26.4.
3. Remove any previous AtomPlus JAR, Polydium and VulkanMod. Put the downloaded JAR in the client instance's `mods` folder.
4. Start Minecraft once to generate `config/atomplus.json`. Close the game before editing it.

On supported systems, AtomPlus can select Vulkan automatically. The change takes effect the next time you start the game. You can switch back in Video Settings.

## Personal use

You can install the official JAR for personal, noncommercial gameplay and share the release link. Ask Atom for written permission before redistributing AtomPlus, including it in a shared modpack or reusing covered code or artwork.

AtomPlus is based on [Polydium](https://github.com/Polyfrost/Polydium) by Polyfrost, used with permission.

[AtomPlus Personal Use License](LICENSE.md) · [Third-party notices](NOTICE.md) · [Report an issue](https://github.com/ATOMGAMERAGA/AtomPlus/issues)
