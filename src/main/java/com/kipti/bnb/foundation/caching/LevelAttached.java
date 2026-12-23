package com.kipti.bnb.foundation.caching;

import com.google.common.collect.MapMaker;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;

public final class LevelAttached<T> {

    private final ConcurrentMap<Level, T> attached = new MapMaker().weakKeys().makeMap();
    private final Function<Level, T> factory;

    public LevelAttached(final Function<Level, T> factory) {
        this.factory = factory;
    }

    public T get(final Level level) {
        return this.attached.computeIfAbsent(level, this.factory);
    }

    public @Nullable T getIfPresent(final Level level) {
        return this.attached.get(level);
    }
}
