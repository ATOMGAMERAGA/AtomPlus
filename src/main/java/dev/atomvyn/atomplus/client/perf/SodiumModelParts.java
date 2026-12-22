package dev.atomvyn.atomplus.client.perf;

//? if sodium {
import net.caffeinemc.mods.sodium.client.render.immediate.model.ModelCuboid;
import net.minecraft.client.model.geom.ModelPart;

import java.lang.invoke.VarHandle;

public final class SodiumModelParts {
    private static final VarHandle CUBOID = ModelPartChildren.find(ModelPart.Cube.class, "sodium$cuboid", ModelCuboid.class);

    public static final boolean CUBOIDS = CUBOID != null;

    private SodiumModelParts() {
    }

    public static ModelCuboid cuboid(ModelPart.Cube cube) {
        return (ModelCuboid) CUBOID.get(cube);
    }
}
//?}
