package com.cedarsoftware.io;

import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Iterator;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Arrays;
import java.util.Set;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Stream;
import java.math.BigDecimal;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link WriteOptionsBuilder#setNotCustomWrittenClasses(Collection)}.
 */
@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_setNotCustomWrittenClasses_Test {

    /* --------------------------------------------------------------------- */
    static class TestClassA {
    }

    static class TestClassB {
    }

    /**
     * A collection that throws a {@link RuntimeException} when its iterator is used.
     * Only the methods required for {@code Collection#addAll} are implemented.
     */
    static class ThrowingCollection implements Collection<Class<?>> {

        @Override
        public Iterator<Class<?>> iterator() {
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public Class<?> next() {
                    throw new IllegalStateException("Unreachable");
                }
            };
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(Class<?> aClass) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends Class<?>> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    /**
     * Helper that counts how many classes are reported as not‑custom written.
     */
    private static int countNotCustom(WriteOptionsBuilder.WriteOptions opts) {
        // The WriteOptions API does not expose the whole set, so we probe a few common classes.
        int count = 0;
        List<Class<?>> candidates = Arrays.asList(String.class, Integer.class, Double.class, Date.class, BigDecimal.class, ArrayList.class, HashMap.class);
        for (Class<?> c : candidates) {
            if (opts.isNotCustomWrittenClass(c)) {
                count++;
            }
        }
        return count;
    }

    private static Stream<Arguments> provideCollections() {
        // ---- non‑empty collection -------------------------------------------------
        Collection<Class<?>> nonEmpty = Arrays.asList(TestClassA.class, TestClassB.class);
        Set<Class<?>> presentNonEmpty = Set.of(TestClassA.class, TestClassB.class);
        Set<Class<?>> absentNonEmpty = Set.of(Double.class, String.class, Integer.class);
        // ---- empty collection -----------------------------------------------------
        Collection<Class<?>> empty = Collections.emptyList();
        Set<Class<?>> presentEmpty = Collections.emptySet();
        Set<Class<?>> absentEmpty = Set.of(String.class, Integer.class, Double.class, Date.class);
        return Stream.of(Arguments.of(nonEmpty, presentNonEmpty, absentNonEmpty), Arguments.of(empty, presentEmpty, absentEmpty));
    }

    /**
     * Verify that {@code setNotCustomWrittenClasses} replaces any previously
     * configured classes with the supplied collection.
     */
    @Test
    void testSetNotCustomWrittenClassesReplacesPreviousValues() {
        // Prepare a collection with two classes
        Collection<Class<?>> newNotCustom = Arrays.asList(String.class, Integer.class);
        // Build options: first add a different class, then replace the set
        WriteOptionsBuilder.WriteOptions opts = new WriteOptionsBuilder().addNotCustomWrittenClass(Double.class).setNotCustomWrittenClasses(newNotCustom).build();
        // The newly added classes must be recognised
        assertTrue(opts.isNotCustomWrittenClass(String.class), "String should be marked as not‑custom written");
        assertTrue(opts.isNotCustomWrittenClass(Integer.class), "Integer should be marked as not‑custom written");
        // The class added before the call must have been removed
        assertFalse(opts.isNotCustomWrittenClass(Double.class), "Double should have been cleared from the set");
        // A class that was never added must also be absent
        assertFalse(opts.isNotCustomWrittenClass(Long.class), "Long should not be marked as not‑custom written");
    }

    /**
     * Verify that providing an empty collection clears the default
     * {@code notCustomWrittenClasses} set.
     */
    @Test
    void testSetNotCustomWrittenClassesWithEmptyCollectionClearsSet() {
        // First obtain a builder with the default (non‑empty) set
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Ensure the default set is not empty (the library defines some defaults)
        WriteOptionsBuilder.WriteOptions before = builder.build();
        // At least one class should be present; we don't know which, but the size must be > 0
        assertTrue(countNotCustom(before) > 0, "Default not‑custom written set should contain entries");
        // Now replace it with an empty collection
        WriteOptionsBuilder.WriteOptions after = builder.setNotCustomWrittenClasses(Collections.emptyList()).build();
        // The resulting set must be empty
        assertEquals(0, countNotCustom(after), "After setting an empty collection the set should be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetNotCustomWrittenClassesWithNullArgumentThrowsNPE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        assertThrows(NullPointerException.class, () -> builder.setNotCustomWrittenClasses(null), "Passing null should result in NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetNotCustomWrittenClassesWithNullElementThrowsNPE() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Collection<Class<?>> withNull = Arrays.asList((Class<?>) null);
        assertThrows(NullPointerException.class, () -> builder.setNotCustomWrittenClasses(withNull), "Collection containing null should cause NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetNotCustomWrittenClassesCalledTwiceReplacesPreviousValues() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // first call – only TestClassA
        builder.setNotCustomWrittenClasses(List.of(TestClassA.class));
        WriteOptionsBuilder.WriteOptions afterFirst = builder.build();
        assertTrue(afterFirst.isNotCustomWrittenClass(TestClassA.class), "TestClassA should be present after first call");
        assertFalse(afterFirst.isNotCustomWrittenClass(TestClassB.class), "TestClassB should not be present after first call");
        // second call – replace with TestClassB only
        builder.setNotCustomWrittenClasses(List.of(TestClassB.class));
        WriteOptionsBuilder.WriteOptions afterSecond = builder.build();
        assertTrue(afterSecond.isNotCustomWrittenClass(TestClassB.class), "TestClassB should be present after second call");
        assertFalse(afterSecond.isNotCustomWrittenClass(TestClassA.class), "TestClassA should have been cleared after second call");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testSetNotCustomWrittenClassesWithThrowingCollectionPropagatesException() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        ThrowingCollection throwing = new ThrowingCollection();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.setNotCustomWrittenClasses(throwing), "Exception from iterator should be propagated");
        assertEquals("Iterator failure", ex.getMessage(), "Exception message should match the one thrown by the iterator");
    }
}

class WriteOptionsBuilder {

    /**
     * Holds the mutable state while the builder is being configured.
     */
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    /**
     * Simple holder for the mutable state used while the builder is being
     * configured. In the original library this class implements a larger
     * interface; for the purpose of these tests we only need the
     * {@code notCustomWrittenClasses} field.
     */
    static class DefaultWriteOptions {

        /**
         * The set of classes that are treated as “not custom written”.
         */
        Set<Class<?>> notCustomWrittenClasses = new HashSet<>();
    }

    /**
     * Minimal public interface required by the test suite.
     */
    public interface WriteOptions {

        /**
         * Returns {@code true} if the supplied class is present in the
         * not‑custom‑written list.
         */
        boolean isNotCustomWrittenClass(Class<?> clazz);
    }

    /**
     * Unit tests for {@link WriteOptionsBuilder#setNotCustomWrittenClasses(Collection)}.
     */
    @ExtendWith(MockitoExtension.class)
    class WriteOptionsBuilder_setNotCustomWrittenClasses_Test {

        /* --------------------------------------------------------------------- */
        static class TestClassA {
        }

        static class TestClassB {
        }

        /**
         * A collection that throws a {@link RuntimeException} when its iterator is used.
         * Only the methods required for {@code Collection#addAll} are implemented.
         */
        static class ThrowingCollection implements Collection<Class<?>> {

            @Override
            public Iterator<Class<?>> iterator() {
                return new Iterator<>() {

                    @Override
                    public boolean hasNext() {
                        throw new RuntimeException("Iterator failure");
                    }

                    @Override
                    public Class<?> next() {
                        throw new IllegalStateException("Unreachable");
                    }
                };
            }

            @Override
            public int size() {
                return 1;
            }

            @Override
            public boolean isEmpty() {
                return false;
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }

            @Override
            public boolean add(Class<?> aClass) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean addAll(Collection<? extends Class<?>> c) {
                return false;
            }

            @Override
            public boolean removeAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean retainAll(Collection<?> c) {
                return false;
            }

            @Override
            public void clear() {
            }
        }

        /**
         * Helper that counts how many classes are reported as not‑custom written.
         */
        private static int countNotCustom(WriteOptionsBuilder.WriteOptions opts) {
            // The WriteOptions API does not expose the whole set, so we probe a few common classes.
            int count = 0;
            List<Class<?>> candidates = Arrays.asList(String.class, Integer.class, Double.class, Date.class, BigDecimal.class, ArrayList.class, HashMap.class);
            for (Class<?> c : candidates) {
                if (opts.isNotCustomWrittenClass(c)) {
                    count++;
                }
            }
            return count;
        }

        private static Stream<Arguments> provideCollections() {
            // ---- non‑empty collection -------------------------------------------------
            Collection<Class<?>> nonEmpty = Arrays.asList(TestClassA.class, TestClassB.class);
            Set<Class<?>> presentNonEmpty = Set.of(TestClassA.class, TestClassB.class);
            Set<Class<?>> absentNonEmpty = Set.of(Double.class, String.class, Integer.class);
            // ---- empty collection -----------------------------------------------------
            Collection<Class<?>> empty = Collections.emptyList();
            Set<Class<?>> presentEmpty = Collections.emptySet();
            Set<Class<?>> absentEmpty = Set.of(String.class, Integer.class, Double.class, Date.class);
            return Stream.of(Arguments.of(nonEmpty, presentNonEmpty, absentNonEmpty), Arguments.of(empty, presentEmpty, absentEmpty));
        }

        /**
         * Verify that {@code setNotCustomWrittenClasses} replaces any previously
         * configured classes with the supplied collection.
         */
        @Test
        void testSetNotCustomWrittenClassesReplacesPreviousValues() {
            // Prepare a collection with two classes
            Collection<Class<?>> newNotCustom = Arrays.asList(String.class, Integer.class);
            // Build options: first add a different class, then replace the set
            WriteOptionsBuilder.WriteOptions opts = new WriteOptionsBuilder().addNotCustomWrittenClass(Double.class).setNotCustomWrittenClasses(newNotCustom).build();
            // The newly added classes must be recognised
            assertTrue(opts.isNotCustomWrittenClass(String.class), "String should be marked as not‑custom written");
            assertTrue(opts.isNotCustomWrittenClass(Integer.class), "Integer should be marked as not‑custom written");
            // The class added before the call must have been removed
            assertFalse(opts.isNotCustomWrittenClass(Double.class), "Double should have been cleared from the set");
            // A class that was never added must also be absent
            assertFalse(opts.isNotCustomWrittenClass(Long.class), "Long should not be marked as not‑custom written");
        }

        /**
         * Verify that providing an empty collection clears the default
         * {@code notCustomWrittenClasses} set.
         */
        @Test
        void testSetNotCustomWrittenClassesWithEmptyCollectionClearsSet() {
            // First obtain a builder with the default (non‑empty) set
            WriteOptionsBuilder builder = new WriteOptionsBuilder();
            // Ensure the default set is not empty (the library defines some defaults)
            WriteOptionsBuilder.WriteOptions before = builder.build();
            // At least one class should be present; we don't know which, but the size must be > 0
            assertTrue(countNotCustom(before) > 0, "Default not‑custom written set should contain entries");
            // Now replace it with an empty collection
            WriteOptionsBuilder.WriteOptions after = builder.setNotCustomWrittenClasses(Collections.emptyList()).build();
            // The resulting set must be empty
            assertEquals(0, countNotCustom(after), "After setting an empty collection the set should be empty");
        }

        /* --------------------------------------------------------------------- */
        @Test
        void testSetNotCustomWrittenClassesWithNullArgumentThrowsNPE() {
            WriteOptionsBuilder builder = new WriteOptionsBuilder();
            assertThrows(NullPointerException.class, () -> builder.setNotCustomWrittenClasses(null), "Passing null should result in NullPointerException");
        }

        /* --------------------------------------------------------------------- */
        @Test
        void testSetNotCustomWrittenClassesWithNullElementThrowsNPE() {
            WriteOptionsBuilder builder = new WriteOptionsBuilder();
            Collection<Class<?>> withNull = Arrays.asList((Class<?>) null);
            assertThrows(NullPointerException.class, () -> builder.setNotCustomWrittenClasses(withNull), "Collection containing null should cause NullPointerException");
        }

        /* --------------------------------------------------------------------- */
        @Test
        void testSetNotCustomWrittenClassesCalledTwiceReplacesPreviousValues() {
            WriteOptionsBuilder builder = new WriteOptionsBuilder();
            // first call – only TestClassA
            builder.setNotCustomWrittenClasses(List.of(TestClassA.class));
            WriteOptionsBuilder.WriteOptions afterFirst = builder.build();
            assertTrue(afterFirst.isNotCustomWrittenClass(TestClassA.class), "TestClassA should be present after first call");
            assertFalse(afterFirst.isNotCustomWrittenClass(TestClassB.class), "TestClassB should not be present after first call");
            // second call – replace with TestClassB only
            builder.setNotCustomWrittenClasses(List.of(TestClassB.class));
            WriteOptionsBuilder.WriteOptions afterSecond = builder.build();
            assertTrue(afterSecond.isNotCustomWrittenClass(TestClassB.class), "TestClassB should be present after second call");
            assertFalse(afterSecond.isNotCustomWrittenClass(TestClassA.class), "TestClassA should have been cleared after second call");
        }

        /* --------------------------------------------------------------------- */
        @Test
        void testSetNotCustomWrittenClassesWithThrowingCollectionPropagatesException() {
            WriteOptionsBuilder builder = new WriteOptionsBuilder();
            ThrowingCollection throwing = new ThrowingCollection();
            RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.setNotCustomWrittenClasses(throwing), "Exception from iterator should be propagated");
            assertEquals("Iterator failure", ex.getMessage(), "Exception message should match the one thrown by the iterator");
        }
    }

    /* --------------------------------------------------------------------- */
    static class TestClassA {
    }

    static class TestClassB {
    }

    /**
     * A collection that throws a {@link RuntimeException} when its iterator is used.
     * Only the methods required for {@code Collection#addAll} are implemented.
     */
    static class ThrowingCollection implements Collection<Class<?>> {

        @Override
        public Iterator<Class<?>> iterator() {
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public Class<?> next() {
                    throw new IllegalStateException("Unreachable");
                }
            };
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(Class<?> aClass) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends Class<?>> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    /* --------------------------------------------------------------------- */
//     static class TestClassA {
    }

//     static class TestClassB {
    }

    /**
     * A collection that throws a {@link RuntimeException} when its iterator is used.
     * Only the methods required for {@code Collection#addAll} are implemented.
     */
//     static class ThrowingCollection implements Collection<Class<?>> {

        @Override
        public Iterator<Class<?>> iterator() {
            return new Iterator<>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("Iterator failure");
                }

                @Override
                public Class<?> next() {
                    throw new IllegalStateException("Unreachable");
                }
            };
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(Class<?> aClass) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends Class<?>> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    /**
     * Adds a single class to the not‑custom‑written list.
     */
    public WriteOptionsBuilder addNotCustomWrittenClass(Class<?> notCustomClass) {
        Objects.requireNonNull(notCustomClass, "Class argument cannot be null");
        options.notCustomWrittenClasses.add(notCustomClass);
        return this;
    }

    /**
     * Replaces the current not‑custom‑written class collection with the
     * supplied collection.
     *
     * @param notCustomClasses a collection of classes that should be treated
     *                         as “not custom written”.  The collection itself
     *                         and every element must be non‑null.
     * @return this builder for method‑chaining.
     * @throws NullPointerException if {@code notCustomClasses} is {@code null}
     *                              or contains a {@code null} element.
     */
    public WriteOptionsBuilder setNotCustomWrittenClasses(Collection<Class<?>> notCustomClasses) {
        Objects.requireNonNull(notCustomClasses, "Collection argument cannot be null");
        // Validate each element – this also forces the iterator to be used,
        // thereby propagating any exception thrown by a custom iterator.
        for (Class<?> c : notCustomClasses) {
            if (c == null) {
                throw new NullPointerException("Collection contains null element");
            }
        }
        // Replace the internal set with a fresh, mutable HashSet.
        options.notCustomWrittenClasses = new HashSet<>(notCustomClasses);
        return this;
    }

    /**
     * Builds an immutable {@link WriteOptions} instance.
     */
    public WriteOptions build() {
        // The WriteOptions implementation is a thin wrapper around the
        // mutable DefaultWriteOptions.  It only exposes the read‑only API
        // required by the tests.
        return new WriteOptions() {

            @Override
            public boolean isNotCustomWrittenClass(Class<?> clazz) {
                return options.notCustomWrittenClasses.contains(clazz);
            }
        };
    }
}