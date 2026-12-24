package com.kipti.bnb.content.kinetics.cogwheel_chain.render;

import com.kipti.bnb.content.kinetics.cogwheel_chain.behaviour.CogwheelChainBehaviour;
import com.kipti.bnb.content.kinetics.cogwheel_chain.graph.CogwheelChain;
import com.kipti.bnb.foundation.behaviour.SuperBlockEntityBehaviour;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;
import java.util.function.Function;

@Environment(EnvType.CLIENT)
public final class CogwheelChainPonderRenderer {

    private CogwheelChainPonderRenderer() {
    }

    public static void submit(final Level level,
                              final List<BlockEntity> blockEntities,
                              final PoseStack poseStack,
                              final SubmitNodeCollector collector) {
        final Function<Vector3f, Integer> lighter = CogwheelChainRenderStates.lighterOf(level);
        for (final BlockEntity blockEntity : blockEntities) {
            final CogwheelChain chain = SuperBlockEntityBehaviour.getOptional(blockEntity, CogwheelChainBehaviour.TYPE)
                    .map(CogwheelChainBehaviour::getControlledChain)
                    .orElse(null);
            if (chain == null)
                continue;

            final CogwheelChainRenderState state =
                    CogwheelChainRenderStates.extractChain(level, blockEntity.getBlockPos(), chain, lighter, null);
            if (state != null)
                state.submit(poseStack, collector, Vec3.ZERO);
        }
    }
}
