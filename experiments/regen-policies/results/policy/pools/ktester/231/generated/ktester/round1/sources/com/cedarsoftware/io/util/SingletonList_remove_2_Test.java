package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SingletonList_remove_2_Test {

    private SingletonList<String> initializedList;

    private SingletonList<String> emptyList;

    @BeforeEach
    void setupBeforeEach() {
        // List with a concrete element.
        initializedList = new SingletonList<>("value");
        // List that has not been initialized (contains the sentinel UNINITIALIZED).
        emptyList = new SingletonList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        initializedList = null;
        emptyList = null;
    }

    /**
     * Supplies a wide range of indices, covering normal, negative,
     * out‑of‑bounds and extreme integer values.
     */
    private static Stream<Integer> indicesProvider() {
        return Stream.of(// typical valid index
        0, // negative index
        -1, // arbitrary positive out‑of‑bounds
        42, // second position (list size is 1)
        1, // extreme positive
        Integer.MAX_VALUE, // extreme negative
        Integer.MIN_VALUE);
    }

    @Test
    void removeIndexUnsupportedWhenInitialized() {
        assertThrows(UnsupportedOperationException.class, () -> initializedList.remove(0), "remove(int) should always throw UnsupportedOperationException");
    }

    @Test
    void removeIndexUnsupportedWhenEmpty() {
        assertThrows(UnsupportedOperationException.class, () -> emptyList.remove(0), "remove(int) should always throw UnsupportedOperationException");
    }

    @Test
    void removeIndexUnsupportedWithNegativeIndex() {
        assertThrows(UnsupportedOperationException.class, () -> initializedList.remove(-1));
    }

    @Test
    void removeIndexUnsupportedWithOutOfBoundsPositiveIndex() {
        assertThrows(UnsupportedOperationException.class, () -> initializedList.remove(5));
    }

    @Test
    void listStateUnchangedAfterRemoveException() {
        // Capture state before the call.
        int sizeBefore = initializedList.size();
        String elementBefore = initializedList.get(0);
        // Attempt removal and expect exception.
        assertThrows(UnsupportedOperationException.class, () -> initializedList.remove(0));
        // Verify that the list is still in the same state.
        assertEquals(sizeBefore, initializedList.size(), "Size should remain unchanged after unsupported remove");
        assertEquals(elementBefore, initializedList.get(0), "Element should remain unchanged after unsupported remove");
    }

    @Test
    void emptyListStateUnchangedAfterRemoveException() {
        // For an empty (uninitialized) list, size is 0.
        assertEquals(0, emptyList.size());
        // Attempt removal and expect exception.
        assertThrows(UnsupportedOperationException.class, () -> emptyList.remove(0));
        // Verify that size is still 0 and no element can be retrieved.
        assertEquals(0, emptyList.size(), "Size should remain 0 after unsupported remove on empty list");
        assertThrows(IndexOutOfBoundsException.class, () -> emptyList.get(0), "Getting element from empty list should still throw IndexOutOfBoundsException");
    }

    /**
     * Verifies that {@code remove(int)} always throws {@link UnsupportedOperationException}
     * with the expected message, regardless of the supplied index.
     *
     * @param index the index to pass to {@code remove}
     */
    @ParameterizedTest(name = "remove({0}) throws UnsupportedOperationException")
    @MethodSource("indicesProvider")
    void removeIndexAlwaysUnsupported(int index) {
        // The list may be either initialized or empty – the behaviour is the same.
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> initializedList.remove(index), "remove(int) should always throw UnsupportedOperationException");
        assertEquals("Cannot remove items to SingletonList", ex.getMessage(), "Exception message must match the contract");
    }
}
