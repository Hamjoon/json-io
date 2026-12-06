package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_retainAll_Test {

    private SingletonList<String> singletonList;

    private Collection<String> otherElements;

    /**
     * Helper collection whose methods all throw RuntimeException.
     * Used to ensure {@code retainAll} throws before touching the collection.
     */
    private static class ThrowingCollection<E> implements Collection<E> {

        private RuntimeException alwaysThrow() {
            return new RuntimeException("Method should not be called");
        }

        @Override
        public int size() {
            throw alwaysThrow();
        }

        @Override
        public boolean isEmpty() {
            throw alwaysThrow();
        }

        @Override
        public boolean contains(Object o) {
            throw alwaysThrow();
        }

        @Override
        public Iterator<E> iterator() {
            throw alwaysThrow();
        }

        @Override
        public Object[] toArray() {
            throw alwaysThrow();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            throw alwaysThrow();
        }

        @Override
        public boolean add(E e) {
            throw alwaysThrow();
        }

        @Override
        public boolean remove(Object o) {
            throw alwaysThrow();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw alwaysThrow();
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            throw alwaysThrow();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw alwaysThrow();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw alwaysThrow();
        }

        @Override
        public void clear() {
            throw alwaysThrow();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a SingletonList containing a single element.
        singletonList = new SingletonList<>("single");
        // Prepare a collection that would normally be used with retainAll.
        otherElements = new ArrayList<>();
        otherElements.add("single");
        otherElements.add("another");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        singletonList = null;
        otherElements = null;
    }

    static Stream<Arguments> provideCollectionsForUnsupported() {
        return Stream.of(Arguments.of("Calling retainAll with a null collection should immediately throw UnsupportedOperationException", null), Arguments.of("Calling retainAll with an empty collection must still throw UnsupportedOperationException", Collections.emptyList()), Arguments.of("Calling retainAll with a non‑empty collection should also throw UnsupportedOperationException", Arrays.asList("a", "b")));
    }

    @Test
    void retainAll_shouldThrowUnsupportedOperationException() {
        // Given: a populated SingletonList and a collection of elements.
        // When/Then: calling retainAll must throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> singletonList.retainAll(otherElements), "retainAll should not be supported for SingletonList");
    }

    /**
     * Group: retainAll throws UnsupportedOperationException
     * Verify that retainAll always throws, regardless of the argument (null, empty, non‑empty).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideCollectionsForUnsupported")
    void retainAll_alwaysThrowsUnsupportedOperationException(String description, Collection<?> collection) {
        // When/Then: calling retainAll must throw UnsupportedOperationException.
        assertThrows(UnsupportedOperationException.class, () -> singletonList.retainAll(collection), description);
    }

    /**
     * Group: retainAll with self reference collection
     * Even when the argument is the same instance as the list itself, the method must still throw.
     */
    @Test
    void retainAll_selfReferenceCollection_throwsUnsupportedOperationException() {
        assertThrows(UnsupportedOperationException.class, () -> singletonList.retainAll(singletonList), "Passing the same SingletonList instance should still throw UnsupportedOperationException");
    }

    /**
     * Group: retainAll with collection that throws on method call
     * The method must throw UnsupportedOperationException before invoking any method on the supplied collection.
     */
    @Test
    void retainAll_throwingCollection_throwsUnsupportedOperationException() {
        Collection<String> throwing = new ThrowingCollection<>();
        assertThrows(UnsupportedOperationException.class, () -> singletonList.retainAll(throwing), "Even a collection that throws on method calls should not be inspected; UnsupportedOperationException must be thrown first");
    }

    /**
     * Group: retainAll with a Set containing the singleton element
     * The type of collection does not affect the unconditional exception.
     */
    @Test
    void retainAll_setContainingElement_throwsUnsupportedOperationException() {
        Set<String> set = Collections.singleton("single");
        assertThrows(UnsupportedOperationException.class, () -> singletonList.retainAll(set), "A Set containing the element should still cause UnsupportedOperationException");
    }

    /**
     * Group: retainAll with an unmodifiable collection containing the element
     * The method must not attempt to modify the collection; it should still throw.
     */
    @Test
    void retainAll_unmodifiableListContainingElement_throwsUnsupportedOperationException() {
        List<String> unmodifiable = Collections.unmodifiableList(Arrays.asList("single"));
        assertThrows(UnsupportedOperationException.class, () -> singletonList.retainAll(unmodifiable), "An unmodifiable List containing the element should still result in UnsupportedOperationException");
    }
}
