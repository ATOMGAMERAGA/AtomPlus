package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.10 {
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import dev.atomvyn.atomplus.client.perf.EntityStateReuse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public class MixinEntityStateHolder implements EntityStateReuse.Holder {
    @Unique
    private EntityRenderState atomplus$reusedState;
    @Unique
    private Object atomplus$reusedStateOwner;
    @Unique
    private int atomplus$reusedStatePass;
    @Unique
    private Object atomplus$etfState;

    @Override
    public EntityRenderState atomplus$reusedState() {
        return this.atomplus$reusedState;
    }

    @Override
    public Object atomplus$reusedStateOwner() {
        return this.atomplus$reusedStateOwner;
    }

    @Override
    public int atomplus$reusedStatePass() {
        return this.atomplus$reusedStatePass;
    }

    @Override
    public void atomplus$setReusedState(EntityRenderState state, Object owner, int pass) {
        this.atomplus$reusedState = state;
        this.atomplus$reusedStateOwner = owner;
        this.atomplus$reusedStatePass = pass;
    }

    @Override
    public Object atomplus$etfState() {
        return this.atomplus$etfState;
    }

    @Override
    public void atomplus$setEtfState(Object state) {
        this.atomplus$etfState = state;
    }
}
//?}
