package dev.atomvyn.atomplus.mixin.client.perf;

//? if >= 1.21.4 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

@Mixin(Model.class)
public abstract class MixinModelPoseReset {
    @Unique
    private ModelPart[] atomplus$parts;

    @WrapOperation(method = "resetPose", at = @At(value = "INVOKE", target = "Ljava/util/List;iterator()Ljava/util/Iterator;"))
    private Iterator<ModelPart> atomplus$resetFromArray(List<ModelPart> allParts, Operation<Iterator<ModelPart>> original) {
        ModelPart[] parts = this.atomplus$parts;
        if (parts == null) {
            this.atomplus$parts = parts = allParts.toArray(new ModelPart[0]);
        }
        for (ModelPart part : parts) {
            part.resetPose();
        }
        return Collections.emptyIterator();
    }
}
//?} else {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.model.AllayModel;
import net.minecraft.client.model.ArmadilloModel;
import net.minecraft.client.model.BatModel;
import net.minecraft.client.model.BreezeModel;
import net.minecraft.client.model.CamelModel;
import net.minecraft.client.model.FrogModel;
import net.minecraft.client.model.SnifferModel;
import net.minecraft.client.model.VexModel;
import net.minecraft.client.model.WardenModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.stream.Stream;

@Mixin({AllayModel.class, ArmadilloModel.class, BatModel.class, BreezeModel.class, CamelModel.class, FrogModel.class, SnifferModel.class, VexModel.class, WardenModel.class})
public abstract class MixinModelPoseReset {
    @Unique
    private ModelPart atomplus$partsRoot;

    @Unique
    private ModelPart[] atomplus$parts;

    @WrapOperation(method = "setupAnim", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/geom/ModelPart;getAllParts()Ljava/util/stream/Stream;"), require = 0)
    private Stream<ModelPart> atomplus$resetFromArray(ModelPart root, Operation<Stream<ModelPart>> original) {
        ModelPart[] parts = this.atomplus$parts;
        if (parts == null || this.atomplus$partsRoot != root) {
            this.atomplus$parts = parts = original.call(root).toArray(ModelPart[]::new);
            this.atomplus$partsRoot = root;
        }
        for (ModelPart part : parts) {
            part.resetPose();
        }
        return Stream.empty();
    }
}
*///?}
