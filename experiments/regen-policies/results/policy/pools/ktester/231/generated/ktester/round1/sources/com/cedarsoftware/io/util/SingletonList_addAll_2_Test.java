package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_addAll_2_Test {

    /* --------------------------------------------------------------
     *  Simple holder class for method source arguments
     * -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final int index;

        final Collection<?> collection;

        final String description;

        ArgumentsHolder(int index, Collection<?> collection, String description) {
            this.index = index;
            this.collection = collection;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Creates a {@link Stream} of arguments for the generic UnsupportedOperationException group.
     */
    private static Stream<ArgumentsHolder> unsupportedAddAllProvider() {
        return Stream.of(// empty collection
        new ArgumentsHolder(0, Collections.emptyList(), "Calling addAll at index 0 with an empty collection should always throw UnsupportedOperationException."), // non‑empty collection
        new ArgumentsHolder(0, Collections.singletonList(1), "Calling addAll at index 0 with a non‑empty collection should still throw UnsupportedOperationException."), // negative index
        new ArgumentsHolder(-1, Collections.singletonList(42), "Even with a negative index, the method must throw UnsupportedOperationException."), // index beyond size
        new ArgumentsHolder(1, Arrays.asList(7, 8), "When the index is beyond the singleton list size, the method still throws UnsupportedOperationException."), // null collection
        new ArgumentsHolder(0, null, "A null collection argument does not change the behavior; the method throws UnsupportedOperationException."));
    }

    /**
     * Creates a {@link Stream} of arguments for the edge‑index group.
     */
    private static Stream<ArgumentsHolder> edgeIndexProvider() {
        return Stream.of(new ArgumentsHolder(Integer.MAX_VALUE, Collections.emptyList(), "Using Integer.MAX_VALUE as the index with an empty collection should still throw UnsupportedOperationException."), new ArgumentsHolder(Integer.MIN_VALUE, Collections.emptyList(), "Using Integer.MIN_VALUE as the index with an empty collection must also result in UnsupportedOperationException."));
    }

    /**
     * Creates a {@link Stream} of arguments for the collection‑edge‑cases group.
     */
    private static Stream<ArgumentsHolder> collectionEdgeCasesProvider() {
        // collection containing a single null element (List.of(null) is illegal, so we build manually)
        List<Object> listWithNull = new ArrayList<>();
        listWithNull.add(null);
        // collection with duplicate elements
        List<Integer> duplicateList = Arrays.asList(1, 1, 1, 1);
        // large collection (size 100)
        List<Integer> largeList = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            largeList.add(i);
        }
        // another SingletonList used as the collection argument
        SingletonList<Integer> anotherSingleton = new SingletonList<>(42);
        return Stream.of(new ArgumentsHolder(0, listWithNull, "A collection that contains a single null element should not change the fact that the method throws UnsupportedOperationException."), new ArgumentsHolder(0, duplicateList, "A collection with duplicate elements (all the same) still leads to UnsupportedOperationException."), new ArgumentsHolder(0, largeList, "A large collection (size 100) is passed; regardless of size, the method must throw UnsupportedOperationException."), new ArgumentsHolder(0, anotherSingleton, "Passing another SingletonList as the collection argument should still result in UnsupportedOperationException."));
    }

    @Test
    void addAllOnEmptyListThrowsUnsupportedOperationException() {
        // GIVEN
        SingletonList<String> list = new SingletonList<>();
        List<String> toAdd = Collections.singletonList("a");
        // THEN
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(0, toAdd), "addAll should be unsupported for an empty SingletonList");
    }

    @Test
    void addAllOnInitializedListThrowsUnsupportedOperationException() {
        // GIVEN
        SingletonList<String> list = new SingletonList<>("x");
        List<String> toAdd = Arrays.asList("y", "z");
        // THEN
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(0, toAdd), "addAll should be unsupported for a populated SingletonList");
    }

    @Test
    void addAllWithNullCollectionThrowsUnsupportedOperationException() {
        // GIVEN
        SingletonList<String> list = new SingletonList<>("x");
        // THEN
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(0, null), "addAll should throw UnsupportedOperationException before checking the collection argument");
    }

    @Test
    void addAllWithInvalidIndexStillThrowsUnsupportedOperationException() {
        // GIVEN
        SingletonList<String> list = new SingletonList<>("x");
        List<String> toAdd = Collections.singletonList("y");
        // Even though index 5 is out of bounds, the method is defined to throw
        // UnsupportedOperationException first, so we expect that exception.
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(5, toAdd), "addAll should always throw UnsupportedOperationException regardless of index");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("unsupportedAddAllProvider")
    void addAll_throwsUnsupportedOperationException(ArgumentsHolder args) {
        // GIVEN
        // empty list is fine; the method never reaches the state check
        SingletonList<Object> list = new SingletonList<>();
        // THEN
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(args.index, args.collection), "addAll should always throw UnsupportedOperationException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("edgeIndexProvider")
    void addAll_edgeIndices_throwUnsupportedOperationException(ArgumentsHolder args) {
        // GIVEN
        SingletonList<Object> list = new SingletonList<>("existing");
        // THEN
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(args.index, args.collection), "addAll should always throw UnsupportedOperationException even with extreme index values");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("collectionEdgeCasesProvider")
    void addAll_collectionEdgeCases_throwUnsupportedOperationException(ArgumentsHolder args) {
        // GIVEN
        SingletonList<Object> list = new SingletonList<>("seed");
        // THEN
        assertThrows(UnsupportedOperationException.class, () -> list.addAll(args.index, args.collection), "addAll should always throw UnsupportedOperationException regardless of collection content");
    }

    @Test
    void addAll_onNullSingletonListReference_throwsNullPointerException() {
        // GIVEN
        SingletonList<Object> list = null;
        // THEN
        assertThrows(NullPointerException.class, () -> list.addAll(0, Collections.emptyList()), "Invoking addAll on a null SingletonList reference should throw NullPointerException before method body execution");
    }
}
