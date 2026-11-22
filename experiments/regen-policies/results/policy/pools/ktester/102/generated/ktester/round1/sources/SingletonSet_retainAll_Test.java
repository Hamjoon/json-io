package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;

class SingletonSet_retainAll_Test {

    private SingletonSet<String> singletonSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a singleton set with a non‑null element.
        singletonSet = new SingletonSet<>("initial");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        singletonSet = null;
    }

    /**
     * Supplies a range of collections to be used in the parameterized test above.
     *
     * <ul>
     *   <li>{@code null} – the method should still throw the exception before any null‑check.</li>
     *   <li>Empty list – no elements to retain, but the set is immutable.</li>
     *   <li>Singleton list with a different type/value – still immutable.</li>
     *   <li>Multi‑element list – immutable.</li>
     *   <li>List containing {@code null} – immutable.</li>
     * </ul>
     *
     * @return a stream of arguments, each wrapping a collection instance.
     */
    private static Stream<Arguments> provideCollectionsForRetainAll() {
        // Null collection
        Arguments nullArg = Arguments.of((Object) null);
        // Empty collection
        Arguments emptyArg = Arguments.of(Collections.emptyList());
        // Collection with a single Integer element
        Arguments singleIntArg = Arguments.of(Collections.singletonList(1));
        // Collection with multiple Integer elements
        Arguments multiIntArg = Arguments.of(Arrays.asList(1, 2, 3));
        // Collection that contains a null element
        List<Object> listWithNull = new ArrayList<>();
        listWithNull.add(null);
        Arguments nullElementArg = Arguments.of(listWithNull);
        return Stream.of(nullArg, emptyArg, singleIntArg, multiIntArg, nullElementArg);
    }

    @Test
    @DisplayName("retainAll should always throw UnsupportedOperationException")
    void retainAll_throwsUnsupportedOperationException() {
        // given
        Collection<String> other = Arrays.asList("a", "b", "c");
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.retainAll(other), "retainAll must throw UnsupportedOperationException");
        assertEquals("Cannot modify singleton set", ex.getMessage(), "Exception message should match the specification");
    }

    @Test
    @DisplayName("retainAll with empty collection still throws UnsupportedOperationException")
    void retainAll_withEmptyCollection_throwsUnsupportedOperationException() {
        // given
        Collection<Object> empty = java.util.Collections.emptyList();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> singletonSet.retainAll(empty));
    }

    @Test
    @DisplayName("retainAll with null collection still throws UnsupportedOperationException")
    void retainAll_withNullCollection_throwsUnsupportedOperationException() {
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> singletonSet.retainAll(null));
    }

    /**
     * Verify that {@code retainAll} always throws {@link UnsupportedOperationException}
     * with the expected message, regardless of the supplied collection.
     */
    @ParameterizedTest(name = "[{index}] retainAll with collection: {0}")
    @MethodSource("provideCollectionsForRetainAll")
    @DisplayName("retainAll always throws UnsupportedOperationException")
    void retainAll_alwaysThrowsUnsupportedOperationException(Collection<?> collection) {
        // when / then
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> singletonSet.retainAll(collection), "retainAll must throw UnsupportedOperationException");
        // The implementation supplies a fixed message – verify it.
        assertEquals("Cannot modify singleton set", ex.getMessage(), "Exception message should match the specification");
    }
}
