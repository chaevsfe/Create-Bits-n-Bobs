package com.kipti.bnb.content.decoration.dyeable;

import com.kipti.bnb.content.decoration.dyeable.pipes.DyeablePipeBehaviour;
import com.kipti.bnb.foundation.caching.LevelAttached;
import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class DyeableTransitionHelper {

    private static final LevelAttached<Map<BlockPos, DyeColor>> CACHED_DYES = new LevelAttached<>($ -> new HashMap<>());
    private static final LevelAttached<Map<BlockPos, DyeColor>> PENDING_PLACEMENT_DYES = new LevelAttached<>($ -> new HashMap<>());

    public static void saveCurrentDye(final Level level, final BlockPos pos) {
        final DyeablePipeBehaviour behaviour = BlockEntityBehaviour.get(level, pos, DyeablePipeBehaviour.TYPE);
        if (behaviour == null || behaviour.getColor() == null) {
            return;
        }

        CACHED_DYES.get(level).put(pos.immutable(), behaviour.getColor());
    }

    public static void applyPreviousDye(final Level level, final BlockPos pos) {
        final DyeColor cachedColor = CACHED_DYES.get(level).remove(pos.immutable());
        if (cachedColor == null) {
            return;
        }

        final DyeablePipeBehaviour behaviour = BlockEntityBehaviour.get(level, pos, DyeablePipeBehaviour.TYPE);
        if (behaviour != null) {
            behaviour.setColor(cachedColor);
        }
    }

    public static void savePendingPlacementColor(final Level level, final BlockPos pos, final DyeColor color) {
        PENDING_PLACEMENT_DYES.get(level).put(pos.immutable(), color);
    }

    @Nullable
    public static DyeColor getPendingPlacementColor(final BlockAndLightGetter world, final BlockPos pos) {
        if (!(world instanceof final Level level)) {
            return null;
        }
        final Map<BlockPos, DyeColor> pendingDyes = PENDING_PLACEMENT_DYES.getIfPresent(level);
        return pendingDyes == null ? null : pendingDyes.get(pos);
    }

    public static void consumePendingPlacementColor(final Level level, final BlockPos pos) {
        PENDING_PLACEMENT_DYES.get(level).remove(pos.immutable());
    }

}
