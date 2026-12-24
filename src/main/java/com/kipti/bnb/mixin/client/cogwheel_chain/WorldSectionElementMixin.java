package com.kipti.bnb.mixin.client.cogwheel_chain;

import com.kipti.bnb.content.kinetics.cogwheel_chain.render.CogwheelChainPonderRenderer;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.zurrtum.create.client.ponder.api.level.PonderLevel;
import com.zurrtum.create.client.ponder.foundation.element.WorldSectionElementImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Environment(EnvType.CLIENT)
@Mixin(value = WorldSectionElementImpl.class, remap = false)
public class WorldSectionElementMixin {

    @Shadow(remap = false)
    List<BlockEntity> renderedBlockEntities;

    @Inject(method = "renderBlockEntities", require = 0, at = @At("TAIL"))
    private void bits_n_bobs$submitChains(final CallbackInfo ci,
                                          @Local(argsOnly = true) final PonderLevel level,
                                          @Local(argsOnly = true) final PoseStack poseStack,
                                          @Local(argsOnly = true) final SubmitNodeCollector collector) {
        CogwheelChainPonderRenderer.submit(level, this.renderedBlockEntities, poseStack, collector);
    }
}
