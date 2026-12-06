package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonList_removeAll_Test {

    private SingletonList<String> emptyList;

    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        emptyList = new SingletonList<>();
        singletonList = new SingletonList<>("value");
    }

    private static Stream<Arguments> provideVariousCollections() {
        return Stream.of(// null collection
        Arguments.of((Collection<?>) null), // empty collection
        Arguments.of(Collections.emptyList()), // collection of integers
        Arguments.of(Arrays.asList(1, 2, 3)), // HashSet of strings
        Arguments.of(new HashSet<>(Arrays.asList("a", "b"))), // singleton collection containing an Integer
        Arguments.of(Collections.singleton(42)), // unmodifiable list of strings
        Arguments.of(Collections.unmodifiableList(Arrays.asList("alpha", "beta"))), // custom anonymous collection reporting size 0
        Arguments.of(new AbstractCollection<Object>() {

            @Override
            public Iterator<Object> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 0;
            }
        }), // collection containing a single null element
        Arguments.of(Arrays.asList((Object) null)), // self‑reference: the SingletonList itself as the argument
        // (created lazily inside the test method)
        // placeholder, will be replaced in test
        Arguments.of((Collection<?>) null));
    }

    private static Stream<Arguments> provideCollectionsForMessageVerification() {
        return Stream.of(Arguments.of(Collections.emptyList(), "Cannot remove items from SingletonList"), Arguments.of(Arrays.asList(1, 2, 3), "Cannot remove items from SingletonList"));
    }

    @Test
    void removeAllOnEmptyListThrowsUnsupportedOperationException() {
        // given
        Collection<String> toRemove = Collections.singleton("any");
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> emptyList.removeAll(toRemove));
        // verify that the list remains unchanged
        assertEquals(0, emptyList.size());
    }

    @Test
    void removeAllOnSingletonListThrowsUnsupportedOperationException() {
        // given
        Collection<String> toRemove = Collections.singleton("value");
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(toRemove));
        // verify that the original element is still present
        assertEquals(1, singletonList.size());
        assertEquals("value", singletonList.get(0));
    }

    @Test
    void removeAllWithNullCollectionThrowsUnsupportedOperationException() {
        // given
        Collection<?> nullCollection = null;
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(nullCollection));
        // list state must be unchanged
        assertEquals(1, singletonList.size());
        assertEquals("value", singletonList.get(0));
    }

    /* -------------------------------------------------------------------------
     * Parameterized tests covering the various collection types that must still
     * result in UnsupportedOperationException.
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] removeAll throws UnsupportedOperationException for collection: {0}")
    @MethodSource("provideVariousCollections")
    void removeAllThrowsUnsupportedOperationException_ForVariousCollections(Collection<?> collection) {
        // The method must throw UnsupportedOperationException regardless of the
        // collection's content, mutability or type.
        assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(collection));
        // Ensure the original singleton element is untouched.
        assertEquals(1, singletonList.size());
        assertEquals("value", singletonList.get(0));
    }

    @Test
    void removeAllThrowsUnsupportedOperationException_WithSelfReference() {
        // self‑reference: pass the same SingletonList instance as the collection argument
        Collection<?> selfReference = singletonList;
        assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(selfReference));
        // list must stay unchanged
        assertEquals(1, singletonList.size());
        assertEquals("value", singletonList.get(0));
    }

    /* -------------------------------------------------------------------------
     * Verify that the exception message is exactly the one defined in the
     * implementation.
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] exception message must be \"{1}\" for collection: {0}")
    @MethodSource("provideCollectionsForMessageVerification")
    void removeAllExceptionMessageVerification(Collection<?> collection, String expectedMessage) {
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(collection));
        assertEquals(expectedMessage, ex.getMessage());
    }

    /* -------------------------------------------------------------------------
     * Ensure removeAll fails fast – it must NOT invoke any method on the
     * supplied collection (size(), iterator(), etc.).  The tests use collections
     * that throw exceptions when those methods are called; if removeAll were to
     * call them the test would fail with the unexpected exception.
     * ---------------------------------------------------------------------- */
    @Test
    void removeAllFailsFastWhenCollectionSizeThrows() {
        Collection<Object> badCollection = new Collection<Object>() {

            @Override
            public int size() {
                throw new IllegalStateException("size called");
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
        // The method should throw UnsupportedOperationException before size() is called.
        assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(badCollection));
        // Verify list unchanged
        assertEquals(1, singletonList.size());
        assertEquals("value", singletonList.get(0));
    }

    @Test
    void removeAllFailsFastWhenCollectionIteratorThrows() {
        Collection<Object> badCollection = new Collection<Object>() {

            @Override
            public Iterator<Object> iterator() {
                throw new RuntimeException("iterator called");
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
        // The method should throw UnsupportedOperationException before iterator() is called.
        assertThrows(UnsupportedOperationException.class, () -> singletonList.removeAll(badCollection));
        // Verify list unchanged
        assertEquals(1, singletonList.size());
        assertEquals("value", singletonList.get(0));
    }
}