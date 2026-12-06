package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SingletonList_addAll_Test {

    /**
     * Instance under test – a singleton list containing a single String element.
     */
    private List<String> singletonList;

    /**
     * A collection that throws a {@code RuntimeException} from every method.
     * Used to ensure {@code SingletonList.addAll} never invokes any method on the supplied collection.
     */
    private static class ThrowingCollection<E> extends AbstractCollection<E> {

        @Override
        public int size() {
            throw new RuntimeException("size called");
        }

        @Override
        public Iterator<E> iterator() {
            throw new RuntimeException("iterator called");
        }

        @Override
        public boolean add(E e) {
            throw new RuntimeException("add called");
        }

        @Override
        public boolean isEmpty() {
            throw new RuntimeException("isEmpty called");
        }

        @Override
        public boolean contains(Object o) {
            throw new RuntimeException("contains called");
        }

        @Override
        public Object[] toArray() {
            throw new RuntimeException("toArray called");
        }

        @Override
        public <T> T[] toArray(T[] a) {
            throw new RuntimeException("toArray(T[]) called");
        }

        @Override
        public boolean remove(Object o) {
            throw new RuntimeException("remove called");
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            throw new RuntimeException("containsAll called");
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            throw new RuntimeException("addAll called");
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new RuntimeException("removeAll called");
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new RuntimeException("retainAll called");
        }

        @Override
        public void clear() {
            throw new RuntimeException("clear called");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh SingletonList for each test.
        singletonList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        singletonList = null;
    }

    private static Stream<Arguments> collectionsProvider() {
        return Stream.of(// null collection
        Arguments.of(null, "null collection"), // empty collection
        Arguments.of(Collections.emptyList(), "empty collection"), // non‑empty collection of same generic type
        Arguments.of(Arrays.asList("element1"), "non‑empty List<String>"), // collection of a different generic type (Integer) – raw type used to bypass compile‑time check
        Arguments.of(Arrays.asList(1, 2, 3), "List<Integer> as raw Collection"), // collection containing null elements
        Arguments.of(Arrays.asList((String) null, "valid"), "List with null element"));
    }

    @Test
    void addAll_throwsUnsupportedOperationException() {
        // GIVEN
        var collection = List.of("another", "item");
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(collection));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    @Test
    void addAllWithEmptyCollection_throwsUnsupportedOperationException() {
        // GIVEN
        // explicit generic type to match List<String>
        var empty = Collections.<String>emptyList();
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(empty));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    @ParameterizedTest(name = "addAll with {1} must throw UnsupportedOperationException")
    @MethodSource("collectionsProvider")
    void addAll_variousInputs_throwsUnsupportedOperationException(Collection<?> c, String description) {
        // WHEN / THEN – cast is safe because the method under test never reads from the collection
        @SuppressWarnings("unchecked")
        Collection<? extends String> casted = (Collection<? extends String>) c;
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(casted), "Expected exception for " + description);
        assertEquals("Cannot add items to SingletonList", ex.getMessage(), "Incorrect message for " + description);
    }

    @Test
    void addAll_withUnmodifiableCollection_throwsUnsupportedOperationException() {
        // GIVEN
        var unmodifiable = Collections.unmodifiableList(Arrays.asList("a", "b"));
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(unmodifiable));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    @Test
    void addAll_withThrowingCollection_throwsUnsupportedOperationException() {
        // GIVEN
        Collection<String> throwing = new ThrowingCollection<>();
        // WHEN / THEN – the method must fail before any collection method is invoked
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(throwing));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
    }

    @Test
    void addAll_exceptionDoesNotModifySingletonListState() {
        // GIVEN
        var newElements = Arrays.asList("newElement");
        // WHEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.addAll(newElements));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
        // THEN – the original element must still be present and size unchanged
        assertEquals(1, singletonList.size(), "Size should remain 1 after exception");
        assertEquals("element", singletonList.get(0), "Original element must be unchanged");
    }
}
