package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_retainAll_Test {

    /**
     * An {@link AbstractCollection} whose {@code size()} method throws a
     * {@link RuntimeException}. The iterator is harmless because the method
     * under test should fail before calling {@code size()}.
     */
    private static class SizeThrowingCollection extends AbstractCollection<Object> {

        @Override
        public Iterator<Object> iterator() {
            return Collections.emptyIterator();
        }

        @Override
        public int size() {
            throw new RuntimeException("size should not be called");
        }
    }

    /**
     * An {@link AbstractCollection} whose {@code iterator()} returns an
     * {@link Iterator} that throws a {@link RuntimeException} on {@code hasNext()}.
     * The {@code retainAll} implementation must throw the
     * {@link UnsupportedOperationException} before touching the iterator.
     */
    private static class IteratorThrowingCollection extends AbstractCollection<Object> {

        @Override
        public Iterator<Object> iterator() {
            return new Iterator<Object>() {

                @Override
                public boolean hasNext() {
                    throw new RuntimeException("iterator broken");
                }

                @Override
                public Object next() {
                    return null;
                }

                @Override
                public void remove() {
                    // no‑op
                }
            };
        }

        @Override
        public int size() {
            return 1;
        }
    }

    /**
     * Supplies a stream of arguments covering all collection variations described
     * in the JSON test cases.
     *
     * @return stream of {@link Arguments}
     */
    static Stream<Arguments> provideCollections() {
        return Stream.of(// null collection
        Arguments.of(null, "null collection"), // Simple standard collections
        Arguments.of(Collections.emptyList(), "empty list"), Arguments.of(Arrays.asList("a"), "list with single element"), Arguments.of(Arrays.asList("a", "b", "c"), "list with multiple elements"), Arguments.of(new HashSet<>(Arrays.asList("x", "y")), "hash set with multiple elements"), Arguments.of(Collections.singleton("only"), "singleton set"), Arguments.of(Arrays.asList(null, "a"), "list containing null and non‑null"), // Collections that would misbehave if accessed
        Arguments.of(new SizeThrowingCollection(), "abstract collection throwing on size()"), Arguments.of(new IteratorThrowingCollection(), "abstract collection with iterator throwing"), // Other collection types
        Arguments.of(new SingletonList<>("elem"), "another SingletonList instance"), Arguments.of(Collections.unmodifiableList(Arrays.asList("a", "b")), "unmodifiable list"), Arguments.of(new LinkedList<>(Arrays.asList("a", "b")), "linked list"), Arguments.of(new TreeSet<>(Arrays.asList("a", "b", "c")), "tree set"), Arguments.of(Collections.emptySet(), "empty set"), Arguments.of(new CopyOnWriteArrayList<>(Collections.singletonList("only")), "CopyOnWriteArrayList with single element"), Arguments.of(Collections.singletonList(null), "singleton list with null"), Arguments.of(Collections.unmodifiableCollection(new ArrayList<>()), "unmodifiable empty collection"), Arguments.of(Collections.emptySortedSet(), "empty sorted set"));
    }

    @Test
    void retainAllOnInitializedListThrowsUnsupportedOperationException() {
        // given
        SingletonList<String> list = new SingletonList<>("a");
        Collection<String> toRetain = Collections.singletonList("a");
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.retainAll(toRetain));
        assertEquals("Cannot remove items from SingletonList", ex.getMessage());
        // verify list unchanged
        assertEquals(1, list.size());
        assertEquals("a", list.get(0));
    }

    @Test
    void retainAllOnEmptyListThrowsUnsupportedOperationException() {
        // given
        SingletonList<String> empty = new SingletonList<>();
        Collection<String> any = Arrays.asList("x", "y");
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> empty.retainAll(any));
        assertEquals("Cannot remove items from SingletonList", ex.getMessage());
        // verify list still empty
        assertEquals(0, empty.size());
    }

    @Test
    void retainAllWithNullCollectionThrowsUnsupportedOperationException() {
        // given
        SingletonList<Integer> list = new SingletonList<>(42);
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.retainAll(null));
        assertEquals("Cannot remove items from SingletonList", ex.getMessage());
        // list must remain unchanged
        assertEquals(1, list.size());
        assertEquals(42, list.get(0));
    }

    @Test
    void retainAllDoesNotModifyListEvenWhenExceptionIsCaught() {
        // given
        SingletonList<String> list = new SingletonList<>("original");
        Collection<String> collection = Collections.emptyList();
        // when
        try {
            list.retainAll(collection);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        // then
        assertEquals(1, list.size());
        assertEquals("original", list.get(0));
    }

    /**
     * Parameterized test that verifies {@code retainAll} throws
     * {@link UnsupportedOperationException} for a wide variety of
     * collection arguments, including {@code null} and collections that
     * would throw exceptions if accessed.
     *
     * @param collection  the collection supplied to {@code retainAll}
     * @param description textual description of the collection (used in test name)
     */
    @ParameterizedTest(name = "{index}: retainAll with {1}")
    @MethodSource("provideCollections")
    void retainAllThrowsUnsupportedOperationException(Collection<?> collection, String description) {
        // given: a non‑empty SingletonList
        SingletonList<String> list = new SingletonList<>("elem");
        // when / then: retainAll must throw the expected exception immediately
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> list.retainAll(collection));
        assertEquals("Cannot remove items from SingletonList", ex.getMessage());
        // verify the list remains unchanged
        assertEquals(1, list.size(), "List size must stay 1");
        assertEquals("elem", list.get(0), "Element must remain unchanged");
    }
}
