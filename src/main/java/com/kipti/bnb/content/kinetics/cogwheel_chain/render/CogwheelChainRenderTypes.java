package com.kipti.bnb.content.kinetics.cogwheel_chain.render;

import com.kipti.bnb.CreateBitsnBobs;
import com.zurrtum.create.client.foundation.render.CreateRenderTypes;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

import java.util.function.Function;

@Environment(EnvType.CLIENT)
final class CogwheelChainRenderTypes {

    private static final Function<Identifier, RenderType> CHAIN = Util.memoize(texture -> RenderType.create(
            CreateBitsnBobs.MOD_ID + ":cogwheel_chain",
            RenderSetup.builder(RenderPipelines.CUTOUT_BLOCK)
                    .withTexture("Sampler0", texture, CreateRenderTypes.CHAIN_SAMPLER)
                    .useLightmap()
                    .useOverlay()
                    .setOutline(RenderSetup.OutlineProperty.AFFECTS_OUTLINE)
                    .createRenderSetup()));

    private CogwheelChainRenderTypes() {
    }

    static RenderType chain(final Identifier texture) {
        return CHAIN.apply(texture);
    }
}
