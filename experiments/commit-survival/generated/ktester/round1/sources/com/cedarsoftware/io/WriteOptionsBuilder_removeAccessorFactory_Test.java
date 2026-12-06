package com.cedarsoftware.io;

import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_removeAccessorFactory_Test {

    private WriteOptionsBuilder builder;

    /**
     * the options instance that will be returned from {@link #build()}
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Simple {@link WriteOptions} implementation that stores a map of {@link AccessorFactory}s.
     * When {@link #getAccessorsForClass(Class)} is called it asks each factory to create an
     * {@link Accessor} for every declared field of the supplied class.
     */
    public static class DefaultWriteOptions implements WriteOptions {

        /**
         * Factories are kept in insertion order – useful for deterministic tests.
         */
        Map<String, AccessorFactory> accessorFactories = new LinkedHashMap<>();

        @Override
        public List<Accessor> getAccessorsForClass(Class<?> cls) {
            List<Accessor> result = new ArrayList<>();
            // all fields of the class
            Field[] fields = cls.getDeclaredFields();
            for (AccessorFactory factory : accessorFactories.values()) {
                for (Field f : fields) {
                    Accessor acc = factory.buildAccessor(f, Collections.emptyMap(), null);
                    if (acc != null) {
                        result.add(acc);
                    }
                }
            }
            return result;
        }
    }

    /**
     * Contract used by the builder and the tests.
     */
    public interface WriteOptions {

        /**
         * Returns all {@link Accessor}s that the configured factories produce
         * for the supplied class.
         *
         * @param cls the class whose fields are to be inspected
         * @return a list of accessors (may be empty but never {@code null})
         */
        List<Accessor> getAccessorsForClass(Class<?> cls);
    }

    /**
     * Simple accessor abstraction – only the name is needed for the tests.
     */
    public interface Accessor {

        String getFieldOrMethodName();
    }

    /**
     * Factory that creates {@link Accessor}s for a given {@link Field}.
     */
    public interface AccessorFactory {

        /**
         * @param field   the field for which an accessor should be created
         * @param options additional options – not used in these tests
         * @param something placeholder – not used in these tests
         * @return an {@link Accessor} or {@code null}
         */
        Accessor buildAccessor(Field field, Map<String, Object> options, String something);
    }

    /**
     * Simple POJO used to request accessors from the built {@link WriteOptionsBuilder.WriteOptions}.
     */
    static class Sample {

        public int value;
    }

    /**
     * Simple POJO used to request accessors from the built {@link WriteOptionsBuilder.WriteOptions}.
     */
//     static class Sample {

        public int value;
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh builder for each test
        builder = new WriteOptionsBuilder();
    }

    /**
     * Builds the {@link WriteOptions} instance that reflects the current
     * builder configuration.
     *
     * @return a {@link WriteOptions} view of the builder state
     */
    public WriteOptions build() {
        return options;
    }

    /**
     * Adds an {@link AccessorFactory} under the supplied name.
     *
     * @param name    the name of the factory (must be non‑null)
     * @param factory the factory instance (must be non‑null)
     * @return this builder (for fluent use)
     */
//     public WriteOptionsBuilder addAccessorFactory(String name, AccessorFactory factory) {
//         if (name == null || factory == null) {
//             return this;
//         }
//         options.accessorFactories.put(name, factory);
//         return this;
//     }

    /**
     * Removes a previously added {@link AccessorFactory}.  The method is tolerant of a {@code null}
     * name and of a name that does not exist.
     *
     * @param factoryName name of the factory to remove; may be {@code null}
     * @return this builder (for fluent use)
     */
//     public WriteOptionsBuilder removeAccessorFactory(String factoryName) {
//         if (factoryName == null) {
//             return this;
//         }
//         options.accessorFactories.remove(factoryName);
//         return this;
//     }
}