package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SingletonSet_addAll_Test {

    private SingletonSet<String> singletonSet;

    /**
     * A minimal {@link Collection} implementation whose {@code iterator()}
     * method deliberately throws a {@link RuntimeException}. This is used to
     * verify that {@code SingletonSet#addAll} fails before it ever attempts
     * to iterate over the supplied collection.
     */
    private static class FaultyCollection<E> implements Collection<E> {

        @Override
        public Iterator<E> iterator() {
            throw new RuntimeException("Iterator failure");
        }

        // The remaining methods are not expected to be called by the test.
        // They are implemented with the simplest possible behavior.
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return true;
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
        public boolean add(E e) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean remove(Object o) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void clear() {
            /* no‑op */
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonSet with a non‑null element for the tests.
        singletonSet = new SingletonSet<>("initial");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        singletonSet = null;
    }

    /**
     * Supplies the different edge‑case collections described in the JSON test
     * specification.
     */
    static Stream<Arguments> edgeCaseCollections() {
        return Stream.of(Arguments.of("Collection containing a single null element", Collections.singletonList(null)), Arguments.of("Self‑reference: passing the SingletonSet instance itself", // The cast is safe because the method accepts Collection<? extends T>
        // and SingletonSet implements Set which extends Collection.
        Collections.singleton((Collection<?>) new SingletonSet<>("initial"))), Arguments.of("Faulty collection whose iterator throws RuntimeException", new FaultyCollection<>()));
    }

    @Test
    @DisplayName("addAll should always throw UnsupportedOperationException")
    void addAll_throwsUnsupportedOperationException() {
        // given
        Collection<String> other = List.of("a", "b", "c");
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll(other), "addAll must throw UnsupportedOperationException");
        // optional: verify the exception message
        assertEquals("Cannot add items to singleton set", ex.getMessage(), "Exception message should match the contract");
    }

    @Test
    @DisplayName("addAll with empty collection still throws UnsupportedOperationException")
    void addAllEmptyCollection_throwsUnsupportedOperationException() {
        // given
        Collection<String> empty = List.of();
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll(empty));
        assertEquals("Cannot add items to singleton set", ex.getMessage());
    }

    @Test
    @DisplayName("addAll with null collection throws UnsupportedOperationException (no NPE)")
    void addAllNullCollection_throwsUnsupportedOperationException() {
        // given
        Collection<String> nullCollection = null;
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll(nullCollection));
        assertEquals("Cannot add items to singleton set", ex.getMessage(), "Null argument must still result in the defined UnsupportedOperationException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeCaseCollections")
    @DisplayName("addAll edge cases should all throw UnsupportedOperationException")
    void addAllEdgeCases_throwsUnsupportedOperationException(String description, Collection<?> collection) {
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.addAll((Collection<? extends String>) collection), description);
        assertEquals("Cannot add items to singleton set", ex.getMessage(), "All edge cases must produce the same exception message");
    }
}
