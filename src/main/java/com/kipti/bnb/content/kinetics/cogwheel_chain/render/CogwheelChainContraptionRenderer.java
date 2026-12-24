package com.kipti.bnb.content.kinetics.cogwheel_chain.render;

import com.cake.struts.content.IAntiClippedShadowLighter;
import com.kipti.bnb.content.kinetics.cogwheel_chain.graph.CogwheelChain;
import com.kipti.bnb.content.kinetics.cogwheel_chain.graph.PathedCogwheelNode;
import com.kipti.bnb.content.kinetics.cogwheel_chain.world.CogwheelChainWorld;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.content.contraptions.Contraption;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Environment(EnvType.CLIENT)
public final class CogwheelChainContraptionRenderer {

    private static final RenderStateDataKey<List<CogwheelChainRenderState>> CHAINS =
            RenderStateDataKey.create(() -> "bits_n_bobs:contraption_cogwheel_chains");

    private CogwheelChainContraptionRenderer() {
    }

    public static void extract(final EntityRenderState state,
                               final Contraption contraption,
                               final Level contraptionLevel,
                               final Level level,
                               final PoseStack.Pose transform,
                               final Matrix4f lightTransform) {
        final CogwheelChainWorld chainWorld = CogwheelChainWorld.getIfPresent(contraptionLevel);
        if (chainWorld == null)
            return;

        final Function<Vector3f, Integer> lighter = lighterOf(contraptionLevel, level, lightTransform);
        final List<CogwheelChainRenderState> chains = new ArrayList<>();
        for (final Map.Entry<BlockPos, CogwheelChain> entry : chainWorld.entries()) {
            final BlockPos controllerPos = entry.getKey();
            final CogwheelChain chain = entry.getValue();
            if (!chain.isComplete(contraptionLevel, controllerPos) || isPartlyHidden(contraption, controllerPos, chain))
                continue;

            final CogwheelChainRenderState chainState =
                    CogwheelChainRenderStates.extractChain(contraptionLevel, controllerPos, chain, lighter, transform);
            if (chainState != null)
                chains.add(chainState);
        }
        if (!chains.isEmpty())
            state.setData(CHAINS, chains);
    }

    public static void submit(final EntityRenderState state,
                              final PoseStack poseStack,
                              final SubmitNodeCollector collector) {
        final List<CogwheelChainRenderState> chains = state.getData(CHAINS);
        if (chains == null)
            return;
        for (final CogwheelChainRenderState chain : chains)
            chain.submit(poseStack, collector, Vec3.ZERO);
    }

    private static boolean isPartlyHidden(final Contraption contraption,
                                          final BlockPos controllerPos,
                                          final CogwheelChain chain) {
        for (final PathedCogwheelNode node : chain.getChainPathCogwheelNodes()) {
            if (contraption.isHiddenInPortal(controllerPos.offset(node.localPos())))
                return true;
        }
        return false;
    }

    private static Function<Vector3f, Integer> lighterOf(final Level contraptionLevel,
                                                         final Level level,
                                                         final Matrix4f lightTransform) {
        final Function<Vector3f, Integer> carriedLight = CogwheelChainRenderStates.lighterOf(contraptionLevel);
        final Function<Vector3f, Integer> worldLight = CogwheelChainRenderStates.lighterOf(level);
        return point -> IAntiClippedShadowLighter.maximizeLight(
                carriedLight.apply(point),
                worldLight.apply(lightTransform.transformPosition(point, new Vector3f())));
    }
}
