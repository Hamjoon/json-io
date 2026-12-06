package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SingletonSet_retainAll_Test {

    /**
     * A deliberately broken {@link Collection} implementation used to ensure that
     * {@code SingletonSet.retainAll} does not interact with the supplied collection
     * before throwing the {@link UnsupportedOperationException}.
     *
     * <p>All methods throw {@link AssertionError} if invoked.</p>
     */
    private static class ThrowingCollection<E> implements Collection<E> {

        private void fail() {
            throw new AssertionError("ThrowingCollection method should never be called");
        }

        @Override
        public int size() {
            fail();
            return 0;
        }

        @Override
        public boolean isEmpty() {
            fail();
            return false;
        }

        @Override
        public boolean contains(Object o) {
            fail();
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            fail();
            return null;
        }

        @Override
        public Object[] toArray() {
            fail();
            return null;
        }

        @Override
        public <T> T[] toArray(T[] a) {
            fail();
            return null;
        }

        @Override
        public boolean add(E e) {
            fail();
            return false;
        }

        @Override
        public boolean remove(Object o) {
            fail();
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            fail();
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            fail();
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            fail();
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            fail();
            return false;
        }

        @Override
        public void clear() {
            fail();
        }
    }

    /**
     * Supplies the collections described in the first JSON group.
     */
    static Stream<Arguments> retainAllUnsupportedArguments() {
        return Stream.of(// empty collection
        Arguments.of(Collections.emptyList()), // non‑empty collection
        Arguments.of(Arrays.asList("a", "b")), // null argument (must still throw UnsupportedOperationException)
        Arguments.of((Collection<?>) null));
    }

    /**
     * Supplies the collections described in the second JSON group.
     */
    static Stream<Arguments> retainAllOtherCollectionsArguments() {
        // a collection that contains exactly the element stored in the set
        Collection<String> singleton = Collections.singleton("element");
        // the set itself as argument
        SingletonSet<String> self = new SingletonSet<>("element");
        // an empty mutable HashSet
        Set<String> emptyHashSet = new HashSet<>();
        // a collection containing a single null element
        List<String> listWithNull = Collections.singletonList(null);
        // a custom collection that throws on any method call
        Collection<Object> throwing = new ThrowingCollection<>();
        return Stream.of(Arguments.of(singleton), Arguments.of(self), Arguments.of(emptyHashSet), Arguments.of(listWithNull), Arguments.of(throwing));
    }

    @Test
    void retainAllOnNonEmptySetThrowsUnsupportedOperationException() {
        // given
        SingletonSet<String> set = new SingletonSet<>("foo");
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.retainAll(Collections.singleton("foo")));
        assertEquals("Cannot modify singleton set", ex.getMessage());
    }

    @Test
    void retainAllOnEmptySetThrowsUnsupportedOperationException() {
        // given
        SingletonSet<String> empty = new SingletonSet<>();
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> empty.retainAll(Collections.singleton("any")));
        assertEquals("Cannot modify singleton set", ex.getMessage());
    }

    @Test
    void retainAllWithNullCollectionStillThrowsUnsupportedOperationException() {
        // given
        SingletonSet<String> set = new SingletonSet<>("foo");
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.retainAll(null));
        assertEquals("Cannot modify singleton set", ex.getMessage());
    }

    /**
     * Verifies that {@code retainAll} always throws {@link UnsupportedOperationException}
     * for a non‑empty {@link SingletonSet}, regardless of the collection supplied.
     */
    @ParameterizedTest(name = "[{index}] retainAll throws for collection: {0}")
    @MethodSource("retainAllUnsupportedArguments")
    void retainAll_throwsUnsupportedOperationException(Collection<?> argument) {
        // given – a singleton set containing a single element
        SingletonSet<String> set = new SingletonSet<>("foo");
        // when / then – the method must throw the expected exception *before* touching the argument
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.retainAll(argument));
        assertEquals("Cannot modify singleton set", ex.getMessage(), "Exception message must match the contract");
    }

    /**
     * Verifies that even when the argument collection appears to be a “valid” mutable
     * collection, {@code retainAll} still throws {@link UnsupportedOperationException}.
     */
    @ParameterizedTest(name = "[{index}] retainAll throws for collection: {0}")
    @MethodSource("retainAllOtherCollectionsArguments")
    void retainAll_otherCollections_throwsUnsupportedOperationException(Collection<?> argument) {
        // given – a singleton set (empty or non‑empty does not matter; use non‑empty)
        SingletonSet<String> set = new SingletonSet<>("element");
        // when / then – the method must throw immediately
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> set.retainAll(argument));
        assertEquals("Cannot modify singleton set", ex.getMessage(), "Exception message must match the contract");
    }
}