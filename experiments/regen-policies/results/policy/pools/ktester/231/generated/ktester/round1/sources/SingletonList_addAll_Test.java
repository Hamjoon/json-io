package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_addAll_Test {

    /**
     * Provides a range of collections (including {@code null}) to be used as the
     * argument for {@code addAll}. The method under test must always throw
     * {@link UnsupportedOperationException} before inspecting the collection.
     */
    static Stream<Arguments> collectionsProvider() {
        return Stream.of(// null collection
        Arguments.of((Collection<String>) null, "null collection"), // empty standard collection
        Arguments.of(Collections.emptyList(), "empty List"), // non‑empty standard collection
        Arguments.of(Arrays.asList("a", "b", "c"), "non‑empty List"), // custom empty collection that could have side‑effects
        Arguments.of(new AbstractCollection<String>() {

            @Override
            public Iterator<String> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 0;
            }
        }, "custom empty AbstractCollection"));
    }

    @Test
    void addAllOnEmptyListThrowsUnsupportedOperationException() {
        SingletonList<String> list = new SingletonList<>();
        Collection<String> toAdd = Arrays.asList("a", "b");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.addAll(toAdd));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
        // Verify that the list is still empty
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());
    }

    @Test
    void addAllOnInitializedListThrowsUnsupportedOperationException() {
        SingletonList<Integer> list = new SingletonList<>(42);
        Collection<Integer> toAdd = Collections.singletonList(99);
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.addAll(toAdd));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
        // Verify that the original element is unchanged
        assertEquals(1, list.size());
        assertEquals(42, list.get(0));
    }

    @Test
    void addAllWithEmptyCollectionThrowsUnsupportedOperationException() {
        SingletonList<String> list = new SingletonList<>("only");
        Collection<String> empty = Collections.emptyList();
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.addAll(empty));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
        // List must remain unchanged
        assertEquals(1, list.size());
        assertEquals("only", list.get(0));
    }

    @Test
    void addAllWithNullCollectionThrowsUnsupportedOperationException() {
        SingletonList<String> list = new SingletonList<>("x");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.addAll(null));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
        // List must remain unchanged
        assertEquals(1, list.size());
        assertEquals("x", list.get(0));
    }

    @ParameterizedTest(name = "addAll throws UnsupportedOperationException for {1}")
    @MethodSource("collectionsProvider")
    void addAllThrowsUnsupportedOperationException_ForVariousCollections(Collection<String> collection, String description) {
        SingletonList<String> list = new SingletonList<>("original");
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.addAll(collection));
        assertEquals("Cannot add items to SingletonList", ex.getMessage(), "Exception message must be consistent for " + description);
        // Verify that the list state is unchanged
        assertEquals(1, list.size(), "List size must remain 1 after exception for " + description);
        assertEquals("original", list.get(0), "Original element must stay unchanged for " + description);
    }

    @Test
    void addAllDoesNotInteractWithMockitoMockCollection() {
        SingletonList<String> list = new SingletonList<>("original");
        @SuppressWarnings("unchecked")
        Collection<String> mockCollection = mock(Collection.class);
        // The method should throw before any interaction with the mock.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.addAll(mockCollection));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
        // Verify that the mock was never touched.
        verifyNoInteractions(mockCollection);
        // List must stay unchanged.
        assertEquals(1, list.size());
        assertEquals("original", list.get(0));
    }

    @Test
    void addAllDoesNotInvokeMethodsOnAggressiveCollection() {
        SingletonList<String> list = new SingletonList<>("original");
        // Collection that throws if iterator() or size() are called.
        Collection<String> aggressive = new Collection<String>() {

            @Override
            public Iterator<String> iterator() {
                throw new IllegalStateException("iterator called");
            }

            @Override
            public int size() {
                throw new IllegalStateException("size called");
            }

            // The remaining methods are irrelevant for this test.
            @Override
            public boolean add(String e) {
                return false;
            }

            @Override
            public boolean remove(Object o) {
                return false;
            }

            @Override
            public boolean addAll(Collection<? extends String> c) {
                return false;
            }

            @Override
            public void clear() {
            }

            @Override
            public boolean contains(Object o) {
                return false;
            }

            @Override
            public boolean containsAll(Collection<?> c) {
                return false;
            }

            @Override
            public boolean equals(Object o) {
                return false;
            }

            @Override
            public int hashCode() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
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
            public Object[] toArray() {
                return new Object[0];
            }

            @Override
            public <T> T[] toArray(T[] a) {
                return a;
            }
        };
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.addAll(aggressive));
        assertEquals("Cannot add items to SingletonList", ex.getMessage());
        // Ensure the list remains unchanged.
        assertEquals(1, list.size());
        assertEquals("original", list.get(0));
    }
}
