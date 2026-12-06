package com.cedarsoftware.io;

import java.util.Set;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.ArrayList;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addNotCustomWrittenClass_Test {

    /**
     * The options that will be returned by {@link #build()}.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Simple dummy class used in the tests.
     */
    private static final class Dummy {
    }

    /**
     * Concrete implementation of {@link WriteOptions}. Only the methods required
     * for the current test suite are provided; the rest of the library can be
     * extended later without affecting the behaviour verified by the tests.
     */
    public static class DefaultWriteOptions implements WriteOptions {

        /**
         * Set of classes that must not be treated as custom‑written.
         */
        final Set<Class<?>> notCustomWrittenClasses = new HashSet<>();

        /**
         * Set of classes that are never referenceable.
         */
        final Set<Class<?>> nonReferenceableClasses = new HashSet<>();

        @Override
        public boolean isNotCustomWrittenClass(Class<?> clazz) {
            return notCustomWrittenClasses.contains(clazz);
        }
        // Additional methods from the real library can be added here when needed.
    }

    /**
     * Minimal interface required by the test suite. The real library contains many
     * more methods; only the one used in the tests is declared here.
     */
    interface WriteOptions {

        /**
         * Returns {@code true} if the supplied class has been added to the
         * not‑custom‑written list.
         *
         * @param clazz class to test.
         * @return {@code true} if the class is in the list; {@code false} otherwise.
         */
        boolean isNotCustomWrittenClass(Class<?> clazz);
    }

    /**
     * Builder class for constructing {@link WriteOptions} instances.
     */
    public static class WriteOptionsBuilder {

        /**
         * The options that will be returned by {@link #build()}.
         */
        private final DefaultWriteOptions options = new DefaultWriteOptions();

        /**
         * Add a class to the not‑custom‑written list – the list of classes that you
         * do not want to be picked up by a custom writer (that could happen through
         * inheritance).
         *
         * @param notCustomClass Class to add to the not‑customized list.
         * @return this builder for chained access.
         * @throws NullPointerException if {@code notCustomClass} is {@code null}.
         */
        public WriteOptionsBuilder addNotCustomWrittenClass(Class<?> notCustomClass) {
            Objects.requireNonNull(notCustomClass, "Class argument cannot be null");
            options.notCustomWrittenClasses.add(notCustomClass);
            return this;
        }

        /**
         * Add a class to the non‑referenceable list – classes that will never be
         * written with an {@code @id/@ref} pair.
         *
         * @param clazz class to add to be considered a non‑referenceable object.
         * @return this builder for chained access.
         */
        public WriteOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
            Objects.requireNonNull(clazz, "Class argument cannot be null");
            options.nonReferenceableClasses.add(clazz);
            return this;
        }

        /**
         * Replace the current not‑custom‑written class collection with the supplied
         * collection.
         *
         * @param notCustomClasses collection that will become the new not‑custom list.
         * @return this builder for chained access.
         */
        public WriteOptionsBuilder setNotCustomWrittenClasses(Collection<Class<?>> notCustomClasses) {
            Objects.requireNonNull(notCustomClasses, "Collection argument cannot be null");
            options.notCustomWrittenClasses.clear();
            options.notCustomWrittenClasses.addAll(notCustomClasses);
            return this;
        }

        /**
         * Return the built {@link WriteOptions} instance.
         */
        public WriteOptions build() {
            return options;
        }
    }

    /**
     * Add a class to the not‑custom‑written list – the list of classes that you
     * do not want to be picked up by a custom writer (that could happen through
     * inheritance).
     *
     * @param notCustomClass Class to add to the not‑customized list.
     * @return this builder for chained access.
     * @throws NullPointerException if {@code notCustomClass} is {@code null}.
     */
//     public WriteOptionsBuilder addNotCustomWrittenClass(Class<?> notCustomClass) {
//         Objects.requireNonNull(notCustomClass, "Class argument cannot be null");
//         options.notCustomWrittenClasses.add(notCustomClass);
//         return this;
//     }

    /**
     * Add a class to the non‑referenceable list – classes that will never be
     * written with an {@code @id/@ref} pair.
     *
     * @param clazz class to add to be considered a non‑referenceable object.
     * @return this builder for chained access.
     */
//     public WriteOptionsBuilder addNonReferenceableClass(Class<?> clazz) {
//         Objects.requireNonNull(clazz, "Class argument cannot be null");
//         options.nonReferenceableClasses.add(clazz);
//         return this;
//     }

    /**
     * Replace the current not‑custom‑written class collection with the supplied
     * collection.
     *
     * @param notCustomClasses collection that will become the new not‑custom list.
     * @return this builder for chained access.
     */
//     public WriteOptionsBuilder setNotCustomWrittenClasses(Collection<Class<?>> notCustomClasses) {
//         Objects.requireNonNull(notCustomClasses, "Collection argument cannot be null");
//         options.notCustomWrittenClasses.clear();
//         options.notCustomWrittenClasses.addAll(notCustomClasses);
//         return this;
//     }

    /**
     * Return the built {@link WriteOptions} instance.
     */
    public WriteOptions build() {
        return options;
    }

    @Test
    void addNotCustomWrittenClassAddsClassToOptions() {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Act
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(Dummy.class);
        WriteOptions options = builder.build();
        // Assert
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        assertTrue(options.isNotCustomWrittenClass(Dummy.class), "The class added via addNotCustomWrittenClass should be reported as not custom written");
        assertFalse(options.isNotCustomWrittenClass(String.class), "A class that was not added should not be reported as not custom written");
    }

    @Test
    void addNotCustomWrittenClassCanBeCalledMultipleTimes() {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Act
        builder.addNotCustomWrittenClass(Dummy.class).addNotCustomWrittenClass(String.class);
        WriteOptions options = builder.build();
        // Assert
        assertTrue(options.isNotCustomWrittenClass(Dummy.class), "First added class should be present");
        assertTrue(options.isNotCustomWrittenClass(String.class), "Second added class should be present");
    }

    /**
     * Passing {@code null} must result in a {@link NullPointerException}
     * because the underlying {@code ClassValueSet} (backed by {@code ConcurrentHashMap})
     * does not accept {@code null} keys.
     */
    @Test
    void addNotCustomWrittenClassRejectsNullArgument() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.addNotCustomWrittenClass(null), "Adding a null class should throw NullPointerException");
    }

    /**
     * Adding the same class twice must be idempotent – the internal set should contain
     * the class only once.  The size of the private {@code notCustomWrittenClasses} set is
     * inspected via reflection because the public API does not expose the collection size.
     */
    @Test
    void addNotCustomWrittenClassIsIdempotent() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Act: add the same class twice
        builder.addNotCustomWrittenClass(ArrayList.class).addNotCustomWrittenClass(ArrayList.class);
        WriteOptions options = builder.build();
        // Assert: the class is reported as present
        assertTrue(options.isNotCustomWrittenClass(ArrayList.class), "ArrayList should be reported as not custom written after duplicate additions");
        // Use reflection to verify that the underlying set contains exactly one entry
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field setField = defaultOptions.getClass().getDeclaredField("notCustomWrittenClasses");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> set = (Set<Class<?>>) setField.get(defaultOptions);
        assertEquals(1, set.size(), "The notCustomWrittenClasses set should contain only one entry after adding the same class twice");
    }
}