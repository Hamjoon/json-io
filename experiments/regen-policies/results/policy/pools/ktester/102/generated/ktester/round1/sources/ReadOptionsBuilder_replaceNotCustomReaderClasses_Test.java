package com.cedarsoftware.io;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_replaceNotCustomReaderClasses_Test {

    private ReadOptionsBuilder builder;

    /**
     * Mutable set that holds the classes supplied via the builder API.
     * (kept for compatibility with the original test – not used directly)
     */
    private final Set<Class<?>> notCustomReadClasses = new HashSet<>();

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test
        builder = new ReadOptionsBuilder();
    }

    private static Stream<Arguments> normalUsageProvider() {
        return Stream.of(
                Arguments.of(
                        Arrays.asList(String.class, ArrayList.class),
                        Set.of(String.class, ArrayList.class),
                        "two distinct classes"),
                Arguments.of(
                        Collections.emptyList(),
                        Set.of(),
                        "empty collection"),
                Arguments.of(
                        Arrays.asList(Integer.class, Integer.class, Double.class),
                        Set.of(Integer.class, Double.class),
                        "duplicate entries")
        );
    }

    /**
     * Adds a single class to the “not‑custom” list.
     *
     * @param notCustomClass class to add; must not be {@code null}
     * @return this builder for chaining
     */
//     public ReadOptionsBuilder addNotCustomReaderClass(Class<?> notCustomClass) {
//         Objects.requireNonNull(notCustomClass, "Class argument cannot be null");
//         notCustomReadClasses.add(notCustomClass);
//         return this;
//     }

    /**
     * Replaces the current “not‑custom” class collection with the supplied one.
     *
     * @param notCustomClasses new collection of classes
     * @return this builder for chaining
     */
//     public ReadOptionsBuilder replaceNotCustomReaderClasses(Collection<Class<?>> notCustomClasses) {
//         Objects.requireNonNull(notCustomClasses, "Collection argument cannot be null");
//         // Clear the existing mutable set.
//         notCustomReadClasses.clear();
//         // Copy elements while performing null‑checks.
//         for (Class<?> cls : notCustomClasses) {
//             if (cls == null) {
//                 throw new NullPointerException("Collection contains null element");
//             }
//             notCustomReadClasses.add(cls);
//         }
//         return this;
//     }

    /**
     * Builds an immutable {@link ReadOptions} snapshot.
     *
     * @return a new {@link ReadOptions} instance
     */
//     public ReadOptions build() {
//         return new ReadOptions(notCustomReadClasses);
//     }

    @Test
    void replaceNotCustomReaderClasses_clearsPreviousAndAddsNew() {
        builder.addNotCustomReaderClass(String.class);
        builder.addNotCustomReaderClass(Integer.class);
        Collection<Class<?>> newNotCustom = Collections.singleton(Double.class);
        builder.replaceNotCustomReaderClasses(newNotCustom);
        ReadOptions options = builder.build();
        assertFalse(options.isNotCustomReaderClass(String.class), "String should have been removed from the not‑custom list");
        assertFalse(options.isNotCustomReaderClass(Integer.class), "Integer should have been removed from the not‑custom list");
        assertTrue(options.isNotCustomReaderClass(Double.class), "Double should be present after replacement");
    }

    @Test
    void replaceNotCustomReaderClasses_withEmptyCollectionResultsInEmptySet() {
        builder.addNotCustomReaderClass(Long.class);
        assertTrue(builder.build().isNotCustomReaderClass(Long.class));
        builder.replaceNotCustomReaderClasses(Collections.emptyList());
        ReadOptions options = builder.build();
        assertFalse(options.isNotCustomReaderClass(Long.class), "Long should have been cleared when an empty collection is supplied");
    }

    @Test
    void replaceNotCustomReaderClasses_deduplicatesInput() {
        Collection<Class<?>> input = Arrays.asList(Integer.class, Integer.class, Double.class);
        builder.replaceNotCustomReaderClasses(input);
        ReadOptions options = builder.build();
        assertTrue(options.isNotCustomReaderClass(Integer.class), "Integer must be present");
        assertTrue(options.isNotCustomReaderClass(Double.class), "Double must be present");
        assertFalse(options.isNotCustomReaderClass(String.class), "String must not be present");
    }

    @Test
    void replaceNotCustomReaderClasses_secondCallReplacesPreviousContents() {
        builder.replaceNotCustomReaderClasses(Arrays.asList(String.class, ArrayList.class));
        builder.replaceNotCustomReaderClasses(Collections.singleton(Integer.class));
        ReadOptions options = builder.build();
        assertFalse(options.isNotCustomReaderClass(String.class));
        assertFalse(options.isNotCustomReaderClass(ArrayList.class));
        assertTrue(options.isNotCustomReaderClass(Integer.class));
    }

    @Test
    void replaceNotCustomReaderClasses_nullCollection_throwsNPE() {
        assertThrows(NullPointerException.class,
                () -> builder.replaceNotCustomReaderClasses(null),
                "Passing null should result in NullPointerException");
    }

    @Test
    void replaceNotCustomReaderClasses_collectionContainingNull_throwsNPE() {
        List<Class<?>> list = new ArrayList<>();
        list.add(null);
        list.add(String.class);
        assertThrows(NullPointerException.class,
                () -> builder.replaceNotCustomReaderClasses(list),
                "Collection containing null element must cause NullPointerException");
    }

    @Test
    @SuppressWarnings("unchecked")
    void replaceNotCustomReaderClasses_collectionWithInvalidElement_throwsClassCastException() {
        List raw = new ArrayList();
        raw.add(42);               // invalid element
        raw.add(String.class);    // valid element
        Collection<Class<?>> bad = raw;
        assertThrows(ClassCastException.class,
                () -> builder.replaceNotCustomReaderClasses(bad),
                "Collection containing non‑Class element should cause ClassCastException");
    }

    @Test
    void replaceNotCustomReaderClasses_collectionIteratorFails_propagatesException() {
        Collection<Class<?>> failingCollection = new Collection<>() {
            @Override public int size() { return 1; }
            @Override public boolean isEmpty() { return false; }
            @Override public boolean contains(Object o) { return false; }
            @Override public Iterator<Class<?>> iterator() {
                return new Iterator<>() {
                    private boolean first = true;
                    @Override public boolean hasNext() { return true; }
                    @Override public Class<?> next() {
                        if (first) {
                            first = false;
                            return String.class;
                        }
                        throw new IllegalStateException("Iterator failure");
                    }
                };
            }
            @Override public Object[] toArray() { return new Object[0]; }
            @Override public <T> T[] toArray(T[] a) { return a; }
            @Override public boolean add(Class<?> e) { return false; }
            @Override public boolean remove(Object o) { return false; }
            @Override public boolean containsAll(Collection<?> c) { return false; }
            @Override public boolean addAll(Collection<? extends Class<?>> c) { return false; }
            @Override public boolean removeAll(Collection<?> c) { return false; }
            @Override public boolean retainAll(Collection<?> c) { return false; }
            @Override public void clear() {}
        };
        IllegalStateException thrown = assertThrows(IllegalStateException.class,
                () -> builder.replaceNotCustomReaderClasses(failingCollection),
                "Exception from iterator should propagate");
        assertEquals("Iterator failure", thrown.getMessage());
    }

    @Test
    void replaceNotCustomReaderClasses_returnsSameBuilderInstance() {
        ReadOptionsBuilder returned = builder.replaceNotCustomReaderClasses(Collections.singleton(Integer.class));
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
    }

    @Test
    void replaceNotCustomReaderClasses_mutableCollectionIsCopied() {
        List<Class<?>> mutable = new ArrayList<>();
        mutable.add(String.class);
        builder.replaceNotCustomReaderClasses(mutable);
        mutable.add(Double.class); // modify after call
        ReadOptions options = builder.build();
        assertTrue(options.isNotCustomReaderClass(String.class), "String must be present");
        assertFalse(options.isNotCustomReaderClass(Double.class), "Double must NOT be present – collection should have been copied");
    }

    @ParameterizedTest(name = "replaceNotCustomReaderClasses normal usage – {2}")
    @MethodSource("normalUsageProvider")
    void replaceNotCustomReaderClasses_normalUsage(Collection<Class<?>> input, Set<Class<?>> expected, String description) {
        builder.replaceNotCustomReaderClasses(input);
        ReadOptions options = builder.build();
        expected.forEach(cls -> assertTrue(options.isNotCustomReaderClass(cls),
                () -> "Expected class " + cls.getName() + " to be present"));
        List<Class<?>> otherCandidates = List.of(String.class, Integer.class, Double.class, ArrayList.class);
        otherCandidates.stream()
                .filter(c -> !expected.contains(c))
                .forEach(c -> assertFalse(options.isNotCustomReaderClass(c),
                        () -> "Class " + c.getName() + " should not be present"));
    }
}