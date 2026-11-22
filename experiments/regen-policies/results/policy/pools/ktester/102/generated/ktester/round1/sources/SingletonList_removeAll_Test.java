package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SingletonList_removeAll_Test {

    /**
     * Instance of the class under test.
     */
    private SingletonList<String> singletonList;

    /**
     * A sample collection used in the tests.
     */
    private Collection<?> sampleCollection;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a non‑null element.
        singletonList = new SingletonList<>("element");
        // Initialise a few different collections that will be passed to removeAll.
        sampleCollection = new ArrayList<>();
//         sampleCollection.add("something");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        singletonList = null;
        sampleCollection = null;
    }

    /**
     * Supplies a stream of arguments where each argument consists of:
     * <ul>
     *   <li>a {@link Collection} instance to pass to {@code removeAll}</li>
     *   <li>a description string (used only for readability in test reports)</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> collectionsProvider() {
        // Empty immutable list
        Collection<?> emptyList = Collections.emptyList();
        // Non‑empty mutable list
        Collection<?> manyElements = Arrays.asList("a", "b", "c");
        // Singleton immutable collection
        Collection<?> singleton = Collections.singleton("only");
        // Null collection (represented as a literal null)
        Collection<?> nullCollection = null;
        // Empty Set
        Collection<?> emptySet = new HashSet<>();
        // Immutable list created via List.of (Java 9+)
        Collection<?> listOfSingleton = List.of("singletonElement");
        // CopyOnWriteArrayList containing a single element
        Collection<?> cowList = new CopyOnWriteArrayList<>(Collections.singletonList("elem"));
        // List of a different generic type (Integer)
        Collection<?> integerList = new ArrayList<>(Arrays.asList(1, 2, 3));
        // Collection whose iterator throws a RuntimeException
        Collection<?> iteratorFailure = new AbstractCollection<Object>() {

            @Override
            public Iterator<Object> iterator() {
                throw new RuntimeException("iterator failure");
            }

            @Override
            public int size() {
                return 1;
            }
        };
        // Collection whose size() throws an IllegalStateException
        Collection<?> sizeFailure = new Collection<Object>() {

            @Override
            public int size() {
                throw new IllegalStateException("size failure");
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
            public Iterator<Object> iterator() {
                return Collections.emptyIterator();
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
            public boolean add(Object e) {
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
            public boolean addAll(Collection<? extends Object> c) {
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
        };
        return Stream.of(arguments(emptyList, "Empty immutable list (Collections.emptyList())"), arguments(manyElements, "Non‑empty list (Arrays.asList)"), arguments(singleton, "Singleton immutable collection (Collections.singleton)"), arguments(nullCollection, "Null collection reference"), arguments(emptySet, "Empty Set (HashSet)"), arguments(listOfSingleton, "Immutable list via List.of"), arguments(cowList, "CopyOnWriteArrayList with one element"), arguments(integerList, "List of Integer values"), arguments(iteratorFailure, "Collection whose iterator throws RuntimeException"), arguments(sizeFailure, "Collection whose size() throws IllegalStateException"));
    }

    @Test
    void removeAll_throwsUnsupportedOperationException_forNonNullCollection() {
        // GIVEN – a non‑null collection (sampleCollection) prepared in @BeforeEach
        // WHEN / THEN – the method must throw UnsupportedOperationException
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(sampleCollection));
        assertEquals("Cannot remove items from SingletonList", ex.getMessage());
    }

    @Test
    void removeAll_throwsUnsupportedOperationException_forEmptyCollection() {
        // GIVEN – an empty collection
        Collection<?> empty = new ArrayList<>();
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(empty));
        assertEquals("Cannot remove items from SingletonList", ex.getMessage());
    }

    @Test
    void removeAll_throwsUnsupportedOperationException_forNullCollection() {
        // GIVEN – a null collection reference
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(null));
        assertEquals("Cannot remove items from SingletonList", ex.getMessage());
    }

    /**
     * Verifies that {@link SingletonList#removeAll(Collection)} throws
     * {@link UnsupportedOperationException} for every collection supplied by
     * {@link #collectionsProvider()}.
     *
     * @param collection the collection to pass to {@code removeAll}
     * @param description a human‑readable description for the test case
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("collectionsProvider")
    void removeAll_alwaysThrowsUnsupportedOperationException(Collection<?> collection, String description) {
        // The description is only used for the test name; it is not needed in the body.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(collection));
        assertEquals("Cannot remove items from SingletonList", ex.getMessage(), "Unexpected message for collection: " + description);
    }
}