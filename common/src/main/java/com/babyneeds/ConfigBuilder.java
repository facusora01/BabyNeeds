package com.babyneeds;

import java.util.function.Supplier;

/** Just the slice of a loader's config builder that {@link Config} uses. */
public interface ConfigBuilder {
    ConfigBuilder comment(String... lines);

    Supplier<Double> defineInRange(String path, double defaultValue, double min, double max);

    Supplier<Integer> defineInRange(String path, int defaultValue, int min, int max);

    Value<Boolean> define(String path, boolean defaultValue);

    /** A config value the mod can also change at runtime, saved back to the file. */
    interface Value<T> extends Supplier<T> {
        void set(T value);
    }

    /** The finished spec, of the loader's own type, for the loader to register. */
    Object build();
}
