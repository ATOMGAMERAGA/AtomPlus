# AtomPlus

## 1.1.1
- Fix chunk sections appearing late when walking past the edge of a nearby wall.
- Fix the fishing line vanishing when the hook goes out of sight.
- Keep entities that carry items with custom models in view, such as furniture and large hats on servers. Their models can reach far past the entity itself.
- Fix fast entities vanishing slightly early when they fly behind terrain.
- Keep leaf holes further out with a low field of view setting, where they are easier to see.
- Settings: one wrong value no longer resets the options after it, and an unreadable file is kept as `atomplus.json.broken` instead of being overwritten.
- Settings: options used while the game starts, such as `parallelBlockStateCache`, now take effect. Options that do nothing on your Minecraft version are no longer written to a new file.
- Free the chunk data kept for occlusion culling when you leave a world.

## 1.1.0
- 26.2 and 26.3: skip mobs, chests and other block entities that are fully hidden behind terrain, as on 26.4.
- 26.2 and 26.3: send only the clouds in view to the GPU, and draw distant leaves without holes.
- 26.2 and 26.3: count the time a Vulkan driver waits for the GPU inside the present call, so chunk occlusion culling turns on there too.
- Write all boxes of a mob, chest or sign model straight into the vertex buffer. The result is identical to what Sodium writes. Turn it off with `fastModelBoxes`.
- Wrap angles without a division, which was a noticeable part of the frame with many mobs around.
- Hand particles to the worker threads in blocks instead of one by one.

## 1.0.4
- New AtomPlus icon.
- One version number for every supported Minecraft version: 26.2, 26.3, 26.4 and 26.4.1.
- 26.2 and 26.3 catch up with the changes made since 1.0.1 and 1.0.2. Features marked for 26.4 in 1.0.3 stay exclusive to 26.4.
- Credit Polydium in the notices.

## 1.0.3
- Add a Minecraft 26.4 and 26.4.1 build for Fabric. Sodium 0.9.4 or later is now required.
- Vulkan: reuse descriptor sets within a frame. 26.4 allocates and writes a new set for every binding change.
- Vulkan: write finished descriptor sets again instead of allocating new ones and resetting the whole pool every frame.
- Send only the clouds in view to the GPU. The picture stays the same.
- Draw distant leaves without holes, from the distance where a hole is smaller than a pixel (48 blocks at 1080p, 96 at 4K). This raises FPS in forests and is almost invisible; turn it off with `distantLeaves`.
- Create and clear the full-screen water mask only while a boat is in view, instead of every frame.
- Skip entities and block entities such as chests that are fully hidden behind terrain.
- Vulkan: count the time a driver waits for the GPU inside the present call, so chunk occlusion culling also turns on there.
- Stop allocating objects for every model normal.
- Avoid a crash with Iris 1.12.5 when more than 1024 particles share a texture sheet. On 26.4.1, use Iris 1.12.5 or later.
- Add settings for the new features: `entityOcclusionCulling`, `descriptorSetReuse`, `waterMaskOnDemand`, `cloudCulling` and `distantLeaves`.

## 1.0.2
- Add a Minecraft 26.3 build for Fabric.
- Keep the same performance features, JSON settings and popup-free behavior as the 26.2 build.

## 1.0.1
- Introduce the AtomPlus Personal Use License and separate third-party notices.
- Update the author and license information shown by Fabric.
- Keep gameplay and performance settings unchanged from 1.0.0.

## 1.0.0
- Target Minecraft 26.2 on Fabric.
- Store settings in a local JSON file.
- Select Vulkan automatically on supported systems and suppress backend popups.
