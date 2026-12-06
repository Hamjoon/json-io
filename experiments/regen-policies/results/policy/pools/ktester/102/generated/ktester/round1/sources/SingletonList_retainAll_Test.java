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

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a non‑null element.
        singletonList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; not strictly required.
        singletonList = null;
    }

    /**
     * Supplies all collection variants that should trigger the unsupported‑operation exception.
     */
    static Stream<Arguments> retainAllUnsupportedCases() {
        return Stream.of(// empty collection
        Arguments.of(Collections.emptyList(), "Calling retainAll with an empty collection should always throw UnsupportedOperationException because SingletonList does not support removal."), // collection with several elements
        Arguments.of(Arrays.asList("a", "b", "c"), "Calling retainAll with a collection that contains elements (including possibly the singleton element) must still throw UnsupportedOperationException."), // null collection
        Arguments.of(null, "Even when null is passed as the argument, retainAll should throw UnsupportedOperationException before any null‑check is performed."), // empty mutable list
        Arguments.of(new ArrayList<>(), "Passing an empty mutable ArrayList should still result in UnsupportedOperationException because removal is not allowed."), // collection containing exactly the stored element
        Arguments.of(Collections.singletonList("element"), "Even when the supplied collection contains exactly the element stored in the SingletonList, retainAll must throw UnsupportedOperationException."), // collection with a null element
        Arguments.of(Arrays.asList((Object) null), "A collection that contains a null element should not be processed; the method must throw UnsupportedOperationException immediately."), // collection with duplicate elements
        Arguments.of(Arrays.asList("a", "a", "a"), "A collection containing duplicate values (none of which match the singleton) still triggers the unsupported‑operation exception."), // unmodifiable collection
        Arguments.of(Collections.unmodifiableCollection(Arrays.asList("x", "y")), "Passing an unmodifiable collection should not change the behavior; the method must still throw UnsupportedOperationException."), // custom abstract collection implementation
        Arguments.of(new AbstractCollection<Object>() {

            @Override
            public Iterator<Object> iterator() {
                return Collections.emptyIterator();
            }

            @Override
            public int size() {
                return 0;
            }
        }, "Even a custom Collection that reports size 0 and provides an empty iterator should cause retainAll to throw UnsupportedOperationException."));
    }

    @Test
    void retainAll_shouldThrowUnsupportedOperationException() {
        // GIVEN
        List<String> collection = Collections.singletonList("element");
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> singletonList.retainAll(collection), "retainAll must throw UnsupportedOperationException");
    }

    @Test
    void retainAll_withEmptyCollection_shouldThrowUnsupportedOperationException() {
        // GIVEN
        List<String> emptyCollection = Collections.emptyList();
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> singletonList.retainAll(emptyCollection), "retainAll must throw UnsupportedOperationException even for empty collections");
    }

    @Test
    void retainAll_withNullCollection_shouldThrowUnsupportedOperationException() {
        // GIVEN
        // null collection reference
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> singletonList.retainAll(null), "retainAll must throw UnsupportedOperationException when collection is null");
    }

    /**
     * Special case where the argument is the {@code SingletonList} itself.
     * This cannot be expressed via the static method source because it needs the
     * instance created in {@link #setupBeforeEach()}.
     */
    @Test
    void retainAll_selfReference_shouldThrowUnsupportedOperationException() {
        // GIVEN a self‑reference
        SingletonList<String> self = singletonList;
        // WHEN / THEN
        assertThrows(UnsupportedOperationException.class, () -> singletonList.retainAll(self), "Providing the SingletonList itself as the argument (self‑reference) must still result in UnsupportedOperationException.");
    }
}
