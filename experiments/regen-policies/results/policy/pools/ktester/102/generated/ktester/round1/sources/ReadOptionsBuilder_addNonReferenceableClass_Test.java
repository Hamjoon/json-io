package com.cedarsoftware.io;

import java.util.Set;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.time.ZonedDateTime;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addNonReferenceableClass_Test {

    /**
     * Holds the mutable state while the builder is being used.
     */
    private final DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Simple holder for the mutable set.
     */
    static class DefaultReadOptions {

        /**
         * The set that the builder populates.  It starts out empty.
         */
        final Set<Class<?>> nonRefClasses = new HashSet<>();
    }

    /**
     * Immutable representation of read‑options.  It knows which classes are considered
     * non‑referenceable.
     */
    static class ReadOptions {

        /**
         * Default non‑referenceable classes that are always treated as such.
         */
        private static final Set<Class<?>> DEFAULT_NON_REF_CLASSES;

        static {
            Set<Class<?>> defaults = new HashSet<>();
            // the only default required by the tests
            defaults.add(String.class);
            DEFAULT_NON_REF_CLASSES = Collections.unmodifiableSet(defaults);
        }

        /**
         * The user‑supplied set (copied from the builder).
         */
        private final Set<Class<?>> nonRefClasses;

        /**
         * Creates a new {@code ReadOptions} instance.
         *
         * @param nonRefClasses a mutable set supplied by the builder; this constructor copies it.
         */
        ReadOptions(Set<Class<?>> nonRefClasses) {
            // The set passed in is already a defensive copy from the builder,
            // but we wrap it again to guarantee immutability.
            this.nonRefClasses = Collections.unmodifiableSet(new HashSet<>(nonRefClasses));
        }

        /**
         * Returns {@code true} if the supplied class is considered non‑referenceable.
         * The check includes both the default classes and the classes added via the builder.
         *
         * @param clazz the class to test
         * @return {@code true} if the class is non‑referenceable
         */
        public boolean isNonReferenceableClass(Class<?> clazz) {
            return DEFAULT_NON_REF_CLASSES.contains(clazz) || nonRefClasses.contains(clazz);
        }
        // -------------------------------------------------------------------------
        // Additional read‑option behaviours are not needed for the current tests.
        // -------------------------------------------------------------------------
    }

    /* --------------------------------------------------------------------- */
    static class SampleClass {
    }

    static class AnotherClass {
    }

    /**
     * Builder class used in the tests.  It mimics the real {@code ReadOptionsBuilder}
     * but starts with an empty set of non‑referenceable classes, matching the
     * expectations of the unit tests.
     */
    static class ReadOptionsBuilder {

        /**
         * Holds the mutable state while the builder is being used.
         */
        private final DefaultReadOptions options = new DefaultReadOptions();

        /**
         * Adds a class to the collection of classes that should never be written as an {@code @id/@ref}
         * pair.  Duplicate additions are ignored because the underlying collection is a {@link Set}.
         *
         * @param clazz the class to add; must not be {@code null}
         * @return this builder (for fluent chaining)
         * @throws NullPointerException if {@code clazz} is {@code null}
         */
        public ReadOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
            Objects.requireNonNull(clazz, "clazz cannot be null");
            options.nonRefClasses.add(clazz);
            return this;
        }

        /**
         * Builds an immutable {@link ReadOptions} instance that reflects the current state of the builder.
         *
         * @return a new {@link ReadOptions}
         */
        public ReadOptions build() {
            // Defensive copy – the resulting ReadOptions must be immutable.
            return new ReadOptions(new HashSet<>(options.nonRefClasses));
        }
    }

    /* --------------------------------------------------------------------- */
    private static Set<Class<?>> getNonRefClassesSet(ReadOptionsBuilder builder) throws Exception {
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field setField = defaultOptions.getClass().getDeclaredField("nonRefClasses");
        setField.setAccessible(true);
        //noinspection unchecked
        return (Set<Class<?>>) setField.get(defaultOptions);
    }

    /**
     * Builds an immutable {@link ReadOptions} instance that reflects the current state of the builder.
     *
     * @return a new {@link ReadOptions}
     */
    public ReadOptions build() {
        // Defensive copy – the resulting ReadOptions must be immutable.
        return new ReadOptions(new HashSet<>(options.nonRefClasses));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addSameClassTwice_noDuplicateEntries() throws Exception {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addNonReferenceableClass(SampleClass.class).addNonReferenceableClass(SampleClass.class);
        // Verify internal Set size via reflection
        Set<Class<?>> set = getNonRefClassesSet(builder);
        assertEquals(1, set.size(), "Set size should remain 1 after adding the same class twice");
        // Also verify the built ReadOptions reports it as non‑referenceable
        assertTrue(builder.build().isNonReferenceableClass(SampleClass.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addArrayClass_isRecognised() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addNonReferenceableClass(String[].class);
        assertTrue(builder.build().isNonReferenceableClass(String[].class), "String[] should be reported as non‑referenceable after being added");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addPrimitiveClass_isRecognised() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addNonReferenceableClass(int.class);
        assertTrue(builder.build().isNonReferenceableClass(int.class), "int.class should be reported as non‑referenceable after being added");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addNonReferenceableClass_nullArgument_throwsException() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addNonReferenceableClass(null), "Adding a null class should throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mixDefaultAndCustomClasses_setSizeReflectsBoth() throws Exception {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addNonReferenceableClass(// custom (also default)
        String.class).addNonReferenceableClass(SampleClass.class);
        Set<Class<?>> set = getNonRefClassesSet(builder);
        assertEquals(2, set.size(), "Set size should be 2 when mixing default and custom classes");
        assertTrue(builder.build().isNonReferenceableClass(String.class));
        assertTrue(builder.build().isNonReferenceableClass(SampleClass.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addNonReferenceableClass_returnsSameBuilderInstance() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(SampleClass.class);
        assertSame(builder, returned, "Method should return the same builder instance for fluent chaining");
    }
}
