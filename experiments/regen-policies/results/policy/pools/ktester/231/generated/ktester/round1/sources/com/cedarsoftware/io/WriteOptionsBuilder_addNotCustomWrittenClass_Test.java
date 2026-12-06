package com.cedarsoftware.io;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.Objects;
import java.util.Collections;

class WriteOptionsBuilder_addNotCustomWrittenClass_Test {

    private WriteOptionsBuilder builder;

    /**
     * Mutable set used while the builder is being configured.
     */
    private final Set<Class<?>> notCustomWrittenClasses = new HashSet<>();

    /**
     * Simple class used only for testing the “not‑custom‑written” feature.
     */
    private static final class Dummy {
    }

    private static final class Other {
    }

    /* -----------------------------------------------------------------
     *  Private immutable implementation of WriteOptions.
     * ----------------------------------------------------------------- */
    private static final class DefaultWriteOptions implements WriteOptions {

        /**
         * Immutable set of classes that are not custom‑written.
         */
        private final Set<Class<?>> notCustomWrittenClasses;

        DefaultWriteOptions(Set<Class<?>> notCustomWrittenClasses) {
            this.notCustomWrittenClasses = notCustomWrittenClasses;
        }

        @Override
        public boolean isNotCustomWrittenClass(Class<?> clazz) {
            return notCustomWrittenClasses.contains(clazz);
        }
    }

    /**
     * Minimal interface required for the test suite.  The real library
     * contains many more methods; only the one used by the tests is
     * declared here.
     */
    public interface WriteOptions {

        /**
         * Determines whether the supplied class is in the not‑custom‑written
         * set.
         *
         * @param clazz class to test.
         * @return {@code true} if the class was added via
         *         {@link WriteOptionsBuilder#addNotCustomWrittenClass(Class)},
         *         otherwise {@code false}.
         */
        boolean isNotCustomWrittenClass(Class<?> clazz);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to guarantee isolation.
        builder = new WriteOptionsBuilder();
    }

    /**
     * Uses reflection to obtain the size of the internal {@code notCustomWrittenClasses}
     * set from a built {@link WriteOptions} instance.
     */
//     private static int getNotCustomWrittenSetSize(WriteOptions opts) throws Exception {
//         // The concrete implementation is the private static class DefaultWriteOptions.
//         Field f = opts.getClass().getDeclaredField("notCustomWrittenClasses");
//         f.setAccessible(true);
//         @SuppressWarnings("unchecked")
//         Set<Class<?>> set = (Set<Class<?>>) f.get(opts);
//         return set.size();
//     }

//     private static Stream<Class<?>> normalClassesProvider() {
//         return Stream.of(String.class, ArrayList.class);
//     }

//     private static Stream<Class<?>> primitiveAndArrayProvider() {
//         return Stream.of(int.class, String[].class);
//     }

    /**
     * Adds a class to the “not‑custom‑written” list.  The class will be
     * recorded as non‑custom‑written in the {@link WriteOptions}
     * produced by {@link #build()}.
     *
     * @param notCustomClass class to add; must not be {@code null}
     * @return this builder for chained calls
     * @throws NullPointerException if {@code notCustomClass} is {@code null}
     */
//     public WriteOptionsBuilder addNotCustomWrittenClass(Class<?> notCustomClass) {
//         // The test expects a NullPointerException for a null argument.
//         Objects.requireNonNull(notCustomClass, "Class argument cannot be null");
//         notCustomWrittenClasses.add(notCustomClass);
//         return this;
//     }

    /**
     * Replaces the current “not‑custom‑written” set with the supplied
     * collection.  Passing {@code null} clears the set.
     *
     * @param classes collection of classes to initialise the set with
     * @return this builder for chained calls
     */
//     public WriteOptionsBuilder setNotCustomWrittenClasses(Collection<Class<?>> classes) {
//         notCustomWrittenClasses.clear();
//         if (classes != null) {
//             notCustomWrittenClasses.addAll(classes);
//         }
//         return this;
//     }

    /**
     * Builds an immutable {@link WriteOptions} instance that reflects the
     * current state of the builder.
     *
     * @return a new {@link WriteOptions} implementation
     */
    public WriteOptions build() {
        // Create an immutable copy of the internal set.
        Set<Class<?>> immutableCopy = Collections.unmodifiableSet(new HashSet<>(notCustomWrittenClasses));
        return new DefaultWriteOptions(immutableCopy);
    }

//     @Test
//     void testAddNullThrowsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> builder.addNotCustomWrittenClass(null), "Passing null to addNotCustomWrittenClass should throw NullPointerException");
//     }
}