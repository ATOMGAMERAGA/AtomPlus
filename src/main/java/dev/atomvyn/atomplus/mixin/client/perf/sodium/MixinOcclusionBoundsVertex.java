package dev.atomvyn.atomplus.mixin.client.perf.sodium;

//? if >= 1.21.8 {
import com.llamalad7.mixinextras.sugar.Local;
import net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder;
import dev.atomvyn.atomplus.client.perf.SectionBounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.vertex.builder.ChunkMeshBufferBuilder", remap = false)
public abstract class MixinOcclusionBoundsVertex implements SectionBounds.PassHolder {
    @Unique
    private int atomplus$pass;
    @Unique
    private boolean atomplus$translucent;
    @Unique
    private SectionBounds.Tracked atomplus$tracked;

    @ModifyVariable(method = "push([Lnet/caffeinemc/mods/sodium/client/render/chunk/vertex/format/ChunkVertexEncoder$Vertex;I)V", at = @At("HEAD"), argsOnly = true)
    private ChunkVertexEncoder.Vertex[] atomplus$trackBounds(ChunkVertexEncoder.Vertex[] vertices, @Local(argsOnly = true) int materialBits) {
        if (this.atomplus$tracked == null)
            this.atomplus$tracked = SectionBounds.tracked();

        if (this.atomplus$tracked.active())
            SectionBounds.include(this.atomplus$tracked, vertices, materialBits, this.atomplus$pass, this.atomplus$translucent);

        return vertices;
    }

    @Override
    public void atomplus$setPass(int pass, boolean translucent) {
        this.atomplus$pass = pass;
        this.atomplus$translucent = translucent;
    }
}
//?}
