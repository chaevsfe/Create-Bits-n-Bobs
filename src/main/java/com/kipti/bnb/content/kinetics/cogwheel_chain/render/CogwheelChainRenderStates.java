package com.kipti.bnb.content.kinetics.cogwheel_chain.render;

import com.cake.struts.content.IAntiClippedShadowLighter;
import com.google.common.collect.MapMaker;
import com.kipti.bnb.content.kinetics.cogwheel_chain.behaviour.CogwheelChainBehaviour;
import com.kipti.bnb.foundation.config.BnbServerSettings;
import com.kipti.bnb.content.kinetics.cogwheel_chain.graph.CogwheelChain;
import com.kipti.bnb.content.kinetics.cogwheel_chain.types.CogwheelChainType;
import com.kipti.bnb.content.kinetics.cogwheel_chain.world.CogwheelChainWorld;
import com.kipti.bnb.foundation.behaviour.SuperBlockEntityBehaviour;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.catnip.animation.AnimationTickHolder;
import com.zurrtum.create.content.kinetics.base.KineticBlockEntity;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * The client half of the cogwheel chain, split across the two phases 26.2 gives a renderer.
 *
 * <p>Chain geometry is rebuilt only when a chain's shape changes, keyed by a signature; the scroll offset and
 * the lighting are the only per-frame work. Nothing here is reachable from a dedicated server: the class is
 * loaded from the client entrypoint by {@link CogwheelChainLevelRenderer}.
 */
@Environment(EnvType.CLIENT)
public final class CogwheelChainRenderStates {

    /**
     * Matches the view distance Create Fly gives its own chain conveyor, whose chains are the closest thing on
     * this platform to these.
     */
    private static final double VIEW_DISTANCE = 256;
    private static final double CULLING_MARGIN = 0.5;

    private static final Map<CogwheelChain, CachedMesh> MESHES = new MapMaker().weakKeys().makeMap();
    private static final List<CogwheelChainRenderState> FRAME_STATES = new ArrayList<>();

    private CogwheelChainRenderStates() {
    }

    public static void clear() {
        MESHES.clear();
        FRAME_STATES.clear();
    }

    public static void extract(final ClientLevel level, final Vec3 cameraPos, final Frustum frustum) {
        FRAME_STATES.clear();

        final Function<Vector3f, Integer> lighter = lighterOf(level);
        for (final Map.Entry<BlockPos, CogwheelChain> entry : CogwheelChainWorld.get(level).entries()) {
            if (isOutOfView(entry.getValue(), entry.getKey(), cameraPos, frustum))
                continue;

            final CogwheelChainRenderState state = extractChain(level, entry.getKey(), entry.getValue(), lighter, null);
            if (state != null)
                FRAME_STATES.add(state);
        }
    }

    public static @Nullable CogwheelChainRenderState extractChain(final Level level,
                                                                  final BlockPos controllerPos,
                                                                  final CogwheelChain chain,
                                                                  final Function<Vector3f, Integer> lighter,
                                                                  final PoseStack.@Nullable Pose transform) {
        if (!(level.getBlockEntity(controllerPos) instanceof final KineticBlockEntity blockEntity))
            return null;

        final CogwheelChainBehaviour behaviour =
                SuperBlockEntityBehaviour.getOptional(blockEntity, CogwheelChainBehaviour.TYPE).orElse(null);
        if (behaviour == null || !behaviour.isController())
            return null;

        final CogwheelChainMesh mesh = meshFor(chain);
        if (mesh == null)
            return null;

        mesh.relight(lighter, controllerPos);

        final float rotationsPerTick = behaviour.getChainRotationFactor() * blockEntity.getSpeed() / (60 * 20);
        final float renderTime = AnimationTickHolder.getRenderTime(level);
        final float offset = rotationsPerTick == 0 ? 0 : (float) (Math.PI * 2 * rotationsPerTick * renderTime);

        return new CogwheelChainRenderState(
                mesh,
                CogwheelChainRenderTypes.chain(chain.getChainType().getRenderTexture()),
                controllerPos,
                offset * mesh.textureSquish(),
                transform);
    }

    public static Function<Vector3f, Integer> lighterOf(final BlockAndLightGetter level) {
        return new IAntiClippedShadowLighter() {
            @Override
            public BlockAndLightGetter getLevel() {
                return level;
            }

            @Override
            public BlockPos getBlockPos() {
                return BlockPos.ZERO;
            }
        }.createGlobalLighter();
    }

    public static void submit(final PoseStack poseStack, final SubmitNodeCollector collector, final Vec3 cameraPos) {
        for (final CogwheelChainRenderState state : FRAME_STATES)
            state.submit(poseStack, collector, cameraPos);
    }

    private static @Nullable CogwheelChainMesh meshFor(final CogwheelChain chain) {
        final CogwheelChainType chainType = chain.getChainType();
        final boolean flipInsideOutside =
                chainType.getRenderType().usesConsistentInsideOutside() && chain.shouldFlipInsideOutside();
        final int signature = Objects.hash(chain.hashCode(), chainType.getKey(), flipInsideOutside);

        final CachedMesh cached = MESHES.get(chain);
        if (cached != null && cached.signature == signature)
            return cached.mesh;
        final CogwheelChainMesh mesh = CogwheelChainMesh.build(chain, flipInsideOutside);
        MESHES.put(chain, new CachedMesh(signature, mesh));
        return mesh;
    }

    private static boolean isOutOfView(final CogwheelChain chain,
                                       final BlockPos controllerPos,
                                       final Vec3 cameraPos,
                                       final Frustum frustum) {
        if (Vec3.atCenterOf(controllerPos).distanceTo(cameraPos) - BnbServerSettings.cogwheelMaxBounds() > VIEW_DISTANCE)
            return true;
        final AABB localBounds = chain.getRenderBounds();
        if (localBounds == null)
            return true;
        final AABB bounds = localBounds.move(controllerPos);
        final Vec3 center = bounds.getCenter();
        final double radius = Math.sqrt(bounds.getXsize() * bounds.getXsize()
                + bounds.getYsize() * bounds.getYsize()
                + bounds.getZsize() * bounds.getZsize()) / 2;
        return center.distanceTo(cameraPos) - radius > VIEW_DISTANCE
                || !frustum.isVisible(bounds.inflate(CULLING_MARGIN));
    }

    private record CachedMesh(int signature, @Nullable CogwheelChainMesh mesh) {
    }
}
