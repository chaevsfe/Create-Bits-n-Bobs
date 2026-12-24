package com.kipti.bnb.mixin.client.cogwheel_chain;

import com.kipti.bnb.content.kinetics.cogwheel_chain.render.CogwheelChainContraptionRenderer;
import com.kipti.bnb.mixin.client.BnbClientMixinPlugin;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.content.contraptions.render.ContraptionEntityRenderer;
import com.zurrtum.create.client.content.contraptions.render.ContraptionEntityRenderer.AbstractContraptionState;
import com.zurrtum.create.client.foundation.render.BlockEntityRenderHelper.BlockEntityListRenderState;
import com.zurrtum.create.client.foundation.virtualWorld.VirtualRenderWorld;
import com.zurrtum.create.content.contraptions.AbstractContraptionEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.BitSet;
import java.util.List;

@Environment(EnvType.CLIENT)
@Mixin(value = ContraptionEntityRenderer.class, remap = false)
public class ContraptionEntityRendererMixin {

    @WrapOperation(method = BnbClientMixinPlugin.CONTRAPTION_EXTRACT, require = 0,
            at = @At(value = "INVOKE", target = BnbClientMixinPlugin.CONTRAPTION_BLOCK_ENTITIES))
    private BlockEntityListRenderState bits_n_bobs$extractChains(final boolean supportsVisualization,
                                                                 final List<BlockEntity> blockEntities,
                                                                 final BitSet shouldRender,
                                                                 final BitSet errored,
                                                                 final VirtualRenderWorld contraptionLevel,
                                                                 final Level level,
                                                                 final PoseStack.Pose transform,
                                                                 final Matrix4f lightTransform,
                                                                 final Vec3 camera,
                                                                 final float partialTick,
                                                                 final Operation<BlockEntityListRenderState> original,
                                                                 @Local(argsOnly = true) final AbstractContraptionEntity entity,
                                                                 @Local(argsOnly = true) final AbstractContraptionState state) {
        CogwheelChainContraptionRenderer.extract(state, entity.getContraption(), contraptionLevel, level, transform, lightTransform);
        return original.call(supportsVisualization, blockEntities, shouldRender, errored, contraptionLevel, level,
                transform, lightTransform, camera, partialTick);
    }

    @Inject(method = BnbClientMixinPlugin.CONTRAPTION_SUBMIT, require = 0, at = @At("TAIL"))
    private void bits_n_bobs$submitChains(final AbstractContraptionState state,
                                          final PoseStack poseStack,
                                          final SubmitNodeCollector collector,
                                          final CameraRenderState camera,
                                          final CallbackInfo ci) {
        CogwheelChainContraptionRenderer.submit(state, poseStack, collector);
    }
}
