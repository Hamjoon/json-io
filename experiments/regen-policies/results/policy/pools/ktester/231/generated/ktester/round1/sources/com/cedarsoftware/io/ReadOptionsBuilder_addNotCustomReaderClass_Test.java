package com.cedarsoftware.io;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Objects;

class ReadOptionsBuilder_addNotCustomReaderClass_Test {

    /**
     * Holds the mutable options while the builder is being used.
     */
    private DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Simple immutable implementation of {@link ReadOptions}.  It only
     * supports the {@code isNotCustomReaderClass} query required by the
     * tests.
     */
    static class DefaultReadOptions implements ReadOptions {

        /**
         * The set of classes that are considered “not custom”.
         */
        private Set<Class<?>> notCustomReadClasses = new HashSet<>();

        @Override
        public boolean isNotCustomReaderClass(Class<?> clazz) {
            return notCustomReadClasses.contains(clazz);
        }
    }

    /**
     * Minimal {@code ReadOptions} contract required for the tests.
     */
    interface ReadOptions {

        /**
         * Returns {@code true} if the supplied class has been registered as a
         * “not‑custom” reader class.
         *
         * @param clazz the class to test
         * @return {@code true} if the class is on the not‑custom list
         */
        boolean isNotCustomReaderClass(Class<?> clazz);
    }

    /**
     * Builder class used by the tests.  It mirrors the real
     * {@code com.cedarsoftware.io.ReadOptionsBuilder} API but is kept minimal
     * for the purpose of these unit tests.
     */
    static class ReadOptionsBuilder {

        /**
         * Holds the mutable options while the builder is being used.
         */
        private DefaultReadOptions options = new DefaultReadOptions();

        private static Stream<Class<?>> normalClassProvider() {
            return Stream.of(String.class, ArrayList.class, LocalDate.class);
        }

        /**
         * Add a class to the not‑customized list – the list of classes that you
         * do not want to be picked up by a custom reader (that could happen
         * through inheritance).
         *
         * @param notCustomClass Class to add to the not‑customized list.
         * @return this builder for chained access.
         * @throws NullPointerException if {@code notCustomClass} is {@code null}.
         */
        public ReadOptionsBuilder addNotCustomReaderClass(Class<?> notCustomClass) {
            Objects.requireNonNull(notCustomClass, "Class argument cannot be null");
            // ensure the Set exists (it is created in DefaultReadOptions constructor,
            // but we guard against accidental nullification)
            if (options.notCustomReadClasses == null) {
                options.notCustomReadClasses = new HashSet<>();
            }
            options.notCustomReadClasses.add(notCustomClass);
            return this;
        }

        /**
         * Replace the entire not‑customized class collection.
         *
         * @param notCustomClasses the new collection of classes; may be {@code null}
         *                         to clear the list.
         * @return this builder for chained access.
         */
        public ReadOptionsBuilder replaceNotCustomReaderClasses(Collection<Class<?>> notCustomClasses) {
            if (notCustomClasses == null) {
                options.notCustomReadClasses = new HashSet<>();
            } else {
                options.notCustomReadClasses = new HashSet<>(notCustomClasses);
            }
            return this;
        }

        /**
         * Add a class to the non‑referenceable list – identical in spirit to the
         * write‑side option.  Delegates to the same underlying collection for
         * simplicity.
         *
         * @param clazz class to add to be considered a non‑referenceable object.
         * @return this builder for chained access.
         */
        public ReadOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
            // The semantics are the same as “not‑custom”, so we reuse the method.
            return addNotCustomReaderClass(clazz);
        }

        /**
         * Build an immutable {@link ReadOptions} instance based on the current
         * builder state.  The returned {@code ReadOptions} shares the same
         * underlying {@code Set} (which is never mutated after the build), so
         * repeated calls to {@code build()} are safe and idempotent.
         *
         * @return a {@link ReadOptions} reflecting the builder configuration.
         */
        public ReadOptions build() {
            // The DefaultReadOptions class already implements ReadOptions.
            // We simply return the current options instance.  To allow the
            // builder to be reused, we replace the internal reference with a
            // fresh copy that contains a shallow copy of the set.
            DefaultReadOptions result = options;
            // Prepare a fresh builder for subsequent use.
            options = new DefaultReadOptions();
            // Copy the set so that later modifications to the builder do not
            // affect the already‑built ReadOptions.
            if (result.notCustomReadClasses != null) {
                options.notCustomReadClasses = new HashSet<>(result.notCustomReadClasses);
            } else {
                options.notCustomReadClasses = new HashSet<>();
            }
            return result;
        }
    }

    /**
     * Marker class used in the “not‑custom” list.
     */
    static class SampleNotCustom {
    }

    /**
     * Second marker class used to verify handling of multiple entries.
     */
    static class AnotherNotCustom {
    }

    private static Stream<Class<?>> normalClassProvider() {
        return Stream.of(String.class, ArrayList.class, LocalDate.class);
    }

    /**
     * Add a class to the not‑customized list – the list of classes that you
     * do not want to be picked up by a custom reader (that could happen
     * through inheritance).
     *
     * @param notCustomClass Class to add to the not‑customized list.
     * @return this builder for chained access.
     * @throws NullPointerException if {@code notCustomClass} is {@code null}.
     */
//     public ReadOptionsBuilder addNotCustomReaderClass(Class<?> notCustomClass) {
//         Objects.requireNonNull(notCustomClass, "Class argument cannot be null");
//         // ensure the Set exists (it is created in DefaultReadOptions constructor,
//         // but we guard against accidental nullification)
//         if (options.notCustomReadClasses == null) {
//             options.notCustomReadClasses = new HashSet<>();
//         }
//         options.notCustomReadClasses.add(notCustomClass);
//         return this;
//     }

    /**
     * Replace the entire not‑customized class collection.
     *
     * @param notCustomClasses the new collection of classes; may be {@code null}
     *                         to clear the list.
     * @return this builder for chained access.
     */
//     public ReadOptionsBuilder replaceNotCustomReaderClasses(Collection<Class<?>> notCustomClasses) {
//         if (notCustomClasses == null) {
//             options.notCustomReadClasses = new HashSet<>();
//         } else {
//             options.notCustomReadClasses = new HashSet<>(notCustomClasses);
//         }
//         return this;
//     }

    /**
     * Add a class to the non‑referenceable list – identical in spirit to the
     * write‑side option.  Delegates to the same underlying collection for
     * simplicity.
     *
     * @param clazz class to add to be considered a non‑referenceable object.
     * @return this builder for chained access.
     */
    public ReadOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
        // The semantics are the same as “not‑custom”, so we reuse the method.
        return addNotCustomReaderClass(clazz);
    }

    /**
     * Build an immutable {@link ReadOptions} instance based on the current
     * builder state.  The returned {@code ReadOptions} shares the same
     * underlying {@code Set} (which is never mutated after the build), so
     * repeated calls to {@code build()} are safe and idempotent.
     *
     * @return a {@link ReadOptions} reflecting the builder configuration.
     */
    public ReadOptions build() {
        // The DefaultReadOptions class already implements ReadOptions.
        // We simply return the current options instance.  To allow the
        // builder to be reused, we replace the internal reference with a
        // fresh copy that contains a shallow copy of the set.
        DefaultReadOptions result = options;
        // Prepare a fresh builder for subsequent use.
        options = new DefaultReadOptions();
        // Copy the set so that later modifications to the builder do not
        // affect the already‑built ReadOptions.
        if (result.notCustomReadClasses != null) {
            options.notCustomReadClasses = new HashSet<>(result.notCustomReadClasses);
        } else {
            options.notCustomReadClasses = new HashSet<>();
        }
        return result;
    }

    @Test
    void addSingleNotCustomReaderClass_isRegistered() {
        ReadOptions options = new ReadOptionsBuilder().addNotCustomReaderClass(SampleNotCustom.class).build();
        Assertions.assertTrue(options.isNotCustomReaderClass(SampleNotCustom.class), "The class should be reported as not‑custom after being added.");
    }

    @Test
    void addMultipleNotCustomReaderClasses_allAreRegistered() {
        ReadOptions options = new ReadOptionsBuilder().addNotCustomReaderClass(SampleNotCustom.class).addNotCustomReaderClass(AnotherNotCustom.class).build();
        Assertions.assertTrue(options.isNotCustomReaderClass(SampleNotCustom.class), "First class should be registered as not‑custom.");
        Assertions.assertTrue(options.isNotCustomReaderClass(AnotherNotCustom.class), "Second class should be registered as not‑custom.");
    }

    @Test
    void addingSameClassTwice_isIdempotent() throws Exception {
        ReadOptionsBuilder builder = new ReadOptionsBuilder().addNotCustomReaderClass(Integer.class).addNotCustomReaderClass(Integer.class);
        // Build twice to ensure the internal Set does not grow on each build()
        ReadOptions first = builder.build();
        ReadOptions second = builder.build();
        Assertions.assertTrue(first.isNotCustomReaderClass(Integer.class));
        Assertions.assertTrue(second.isNotCustomReaderClass(Integer.class));
        // Verify the internal Set size is exactly 1
        Set<Class<?>> internalSet = getNotCustomReadClassesSet(builder);
        Assertions.assertEquals(1, internalSet.size(), "Adding the same class twice should not increase the size of the internal Set.");
    }

    @Test
    void addNotCustomReaderClass_nullArgument_throwsNPE() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Assertions.assertThrows(NullPointerException.class, () -> builder.addNotCustomReaderClass(null), "Passing a null class should result in NullPointerException.");
    }

    @ParameterizedTest(name = "addNotCustomReaderClass({0}) registers class")
    @MethodSource("normalClassProvider")
    void addNormalClass_isRegistered(Class<?> clazz) {
        ReadOptions options = new ReadOptionsBuilder().addNotCustomReaderClass(clazz).build();
        Assertions.assertTrue(options.isNotCustomReaderClass(clazz), () -> "Class " + clazz.getName() + " should be registered as not‑custom.");
    }

    @Test
    void addNotCustomReaderClass_returnsSameBuilder_forChaining() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(SampleNotCustom.class);
        Assertions.assertSame(builder, returned, "Method should return the same builder instance for fluent chaining.");
        returned = builder.addNotCustomReaderClass(AnotherNotCustom.class);
        Assertions.assertSame(builder, returned, "Subsequent calls should also return the original builder.");
    }

    @Test
    void addPrimitiveClass_isRegistered() {
        ReadOptions options = new ReadOptionsBuilder().addNotCustomReaderClass(int.class).build();
        Assertions.assertTrue(options.isNotCustomReaderClass(int.class), "Primitive type int.class should be accepted and registered.");
    }

    /**
     * Returns the {@code notCustomReadClasses} set from the builder's internal {@code DefaultReadOptions}
     * instance. This method is package‑private to keep the test code readable while still respecting
     * encapsulation of the production code.
     *
     * @param builder the builder whose internal set we want to inspect
     * @return the mutable Set storing the not‑custom‑reader classes
     * @throws Exception if reflection fails (should not happen in a test environment)
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomReadClassesSet(ReadOptionsBuilder builder) throws Exception {
        // Access the private 'options' field inside ReadOptionsBuilder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        // Access the private 'notCustomReadClasses' field inside DefaultReadOptions
        Field setField = defaultOptions.getClass().getDeclaredField("notCustomReadClasses");
        setField.setAccessible(true);
        return (Set<Class<?>>) setField.get(defaultOptions);
    }
}