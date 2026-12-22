package dev.atomvyn.atomplus.mixin.client.perf;

// 26.4 computes the camera fog type once per frame itself
//? if < 26.4 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
//? if >= 26.1 {
import net.minecraft.client.renderer.Projection;
//?}
import net.minecraft.core.BlockPos;
//? if < 1.21.11
/^import net.minecraft.world.level.BlockGetter;^/
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import dev.atomvyn.atomplus.client.perf.PerfClock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(value = Camera.class, priority = 999)
public abstract class MixinCameraFluidCache {
    @Shadow
    private boolean initialized;
    @Shadow
    private /^? if >= 1.21.11 {^/Level/^?} else {^//^BlockGetter^//^?}^/ level;
    @Shadow
    private Vec3 position;
    @Shadow
    @Final
    private BlockPos.MutableBlockPos blockPosition;
    @Shadow
    @Final
    private Vector3f forwards;
    @Shadow
    @Final
    private Vector3f up;
    @Shadow
    @Final
    private Vector3f left;
    //? if >= 26.1 {
    @Shadow
    @Final
    private Projection projection;
    @Shadow
    @Final
    private Minecraft minecraft;
    //?}

    @Unique
    private long atomplus$fluidFrame = -1L;
    @Unique
    private long atomplus$fluidTick;
    @Unique
    private boolean atomplus$fluidInitialized;
    @Unique
    private /^? if >= 1.21.11 {^/Level/^?} else {^//^BlockGetter^//^?}^/ atomplus$fluidLevel;
    @Unique
    private Vec3 atomplus$fluidPosition;
    @Unique
    private long atomplus$fluidBlockPos;
    @Unique
    private final Vector3f atomplus$fluidForwards = new Vector3f();
    @Unique
    private final Vector3f atomplus$fluidUp = new Vector3f();
    @Unique
    private final Vector3f atomplus$fluidLeft = new Vector3f();
    @Unique
    private float atomplus$fluidWidth;
    @Unique
    private float atomplus$fluidHeight;
    @Unique
    private float atomplus$fluidZNear;
    @Unique
    private int atomplus$fluidFov;
    @Unique
    private FogType atomplus$fluid;

    @WrapMethod(method = "getFluidInCamera")
    private FogType atomplus$inline$cacheFluid(Operation<FogType> original) {
        long frame = PerfClock.frame;
        long tick = PerfClock.tick;
        long blockPos = this.blockPosition.asLong();
        //? if >= 26.1 {
        float width = this.projection.width();
        float height = this.projection.height();
        float zNear = this.projection.zNear();
        int fov = this.minecraft.options.fov().get();
        //?} else {
        /^Minecraft minecraft = Minecraft.getInstance();
        float width = minecraft.getWindow().getWidth();
        float height = minecraft.getWindow().getHeight();
        float zNear = 0.05F;
        int fov = minecraft.options.fov().get();
        ^///?}
        if (this.atomplus$fluidFrame == frame
            && this.atomplus$fluidTick == tick
            && this.atomplus$fluidInitialized == this.initialized
            && this.atomplus$fluidLevel == this.level
            && this.atomplus$fluidPosition == this.position
            && this.atomplus$fluidBlockPos == blockPos
            && this.atomplus$fluidWidth == width
            && this.atomplus$fluidHeight == height
            && this.atomplus$fluidZNear == zNear
            && this.atomplus$fluidFov == fov
            && this.atomplus$fluidForwards.equals(this.forwards)
            && this.atomplus$fluidUp.equals(this.up)
            && this.atomplus$fluidLeft.equals(this.left)) {
            return this.atomplus$fluid;
        }
        FogType fluid = original.call();
        this.atomplus$fluidFrame = frame;
        this.atomplus$fluidTick = tick;
        this.atomplus$fluidInitialized = this.initialized;
        this.atomplus$fluidLevel = this.level;
        this.atomplus$fluidPosition = this.position;
        this.atomplus$fluidBlockPos = blockPos;
        this.atomplus$fluidWidth = width;
        this.atomplus$fluidHeight = height;
        this.atomplus$fluidZNear = zNear;
        this.atomplus$fluidFov = fov;
        this.atomplus$fluidForwards.set(this.forwards);
        this.atomplus$fluidUp.set(this.up);
        this.atomplus$fluidLeft.set(this.left);
        this.atomplus$fluid = fluid;
        return fluid;
    }
}
*///?}
