package com.kipti.bnb.foundation.behaviour;

import com.kipti.bnb.CreateBitsnBobs;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.foundation.blockEntity.SmartBlockEntity;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/** Delivers vanilla interaction events to the behaviours this mod attaches to other mods' block entities. */
public final class BnbBehaviourEvents {

    private static final Identifier SERVER_USE_PHASE = CreateBitsnBobs.asResource("server_use");

    private BnbBehaviourEvents() {
    }

    public static void register() {
        UseBlockCallback.EVENT.addPhaseOrdering(Event.DEFAULT_PHASE, SERVER_USE_PHASE);
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) ->
                level.isClientSide() ? useItemOn(player, level, hand, hitResult) : InteractionResult.PASS);
        UseBlockCallback.EVENT.register(SERVER_USE_PHASE, (player, level, hand, hitResult) ->
                level.isClientSide() ? InteractionResult.PASS : useItemOn(player, level, hand, hitResult));
    }

    private static InteractionResult useItemOn(final Player player, final Level level, final InteractionHand hand,
                                               final BlockHitResult hitResult) {
        if (player.isSpectator())
            return InteractionResult.PASS;
        final BlockPos pos = hitResult.getBlockPos();
        if (!(level.getBlockEntity(pos) instanceof final SmartBlockEntity blockEntity))
            return InteractionResult.PASS;
        final BlockUseEvent event = new BlockUseEvent(level, pos, player, player.getItemInHand(hand));
        for (final BlockEntityBehaviour<?> behaviour : blockEntity.getAllBehaviours()) {
            if (behaviour instanceof final SuperBlockEntityBehaviour superBehaviour)
                superBehaviour.onItemUse(event);
            if (event.isCanceled())
                return event.getCancellationResult();
        }
        return InteractionResult.PASS;
    }

    public static void notifyBroken(final Level level, final BlockPos pos, final Player player) {
        if (!(level.getBlockEntity(pos) instanceof final SmartBlockEntity smartBlockEntity))
            return;
        for (final BlockEntityBehaviour<?> behaviour : smartBlockEntity.getAllBehaviours())
            if (behaviour instanceof final SuperBlockEntityBehaviour superBehaviour)
                superBehaviour.onBlockBroken(player);
    }
}
