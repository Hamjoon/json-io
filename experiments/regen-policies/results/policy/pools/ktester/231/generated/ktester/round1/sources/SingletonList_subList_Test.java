package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class SingletonList_subList_Test {

    private SingletonList<String> emptyList;

    private SingletonList<String> initializedList;

    private SingletonList<String> uninitializedList;

    @BeforeEach
    void setupBeforeEach() {
        // element == UNINITIALIZED
        emptyList = new SingletonList<>();
        // The class provides a constructor that accepts an element – used by the original test suite.
        // element == "foo"
        initializedList = new SingletonList<>("foo");
        // another reference for clarity
        uninitializedList = new SingletonList<>();
    }

    private static Stream<Arguments> invalidIndexProvider() {
        return Stream.of(// fromIndex not 0
        Arguments.of(1, 1), // toIndex not 1
        Arguments.of(0, 2), // negative fromIndex
        Arguments.of(-1, 1), // negative toIndex
        Arguments.of(0, -5), // fromIndex > toIndex
        Arguments.of(2, 1), // fromIndex > toIndex (both non‑zero)
        Arguments.of(5, 3), // both negative
        Arguments.of(-5, -5));
    }

    @Test
    void emptyList_subListZeroZero_returnsEmpty() {
        List<String> sub = emptyList.subList(0, 0);
        assertTrue(sub.isEmpty(), "subList(0,0) on an empty list should be empty");
    }

    @Test
    void emptyList_subListZeroOne_returnsEmpty() {
        List<String> sub = emptyList.subList(0, 1);
        assertTrue(sub.isEmpty(), "subList(0,1) on an uninitialized list should be empty");
    }

    @Test
    void emptyList_subListInvalidFromIndex_throws() {
        assertThrows(IndexOutOfBoundsException.class, () -> emptyList.subList(1, 1), "subList with fromIndex != 0 should throw");
    }

    @Test
    void emptyList_subListInvalidToIndex_throws() {
        assertThrows(IndexOutOfBoundsException.class, () -> emptyList.subList(0, 2), "subList with toIndex > 1 should throw");
    }

    @Test
    void initializedList_subListZeroZero_returnsEmpty() {
        List<String> sub = initializedList.subList(0, 0);
        assertTrue(sub.isEmpty(), "subList(0,0) on an initialized list should be empty");
    }

    @Test
    void initializedList_subListZeroOne_returnsSingleton() {
        List<String> sub = initializedList.subList(0, 1);
        assertEquals(Collections.singletonList("foo"), sub, "subList(0,1) should return a list containing the sole element");
    }

    @Test
    void initializedList_subListFromIndexOne_throws() {
        assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(1, 1), "subList with fromIndex != 0 should throw");
    }

    @Test
    void initializedList_subListToIndexZero_throws() {
        assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(0, 0 - 1), "negative toIndex should throw");
    }

    @Test
    void initializedList_subListInvalidRange_throws() {
        assertAll(() -> assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(1, 0), "fromIndex > toIndex should throw"), () -> assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(0, 2), "toIndex > 1 should throw"));
    }

    @Test
    void nullElementList_subListZeroOne_returnsSingletonWithNull() {
        // Set the element to null explicitly
        SingletonList<String> nullElementList = new SingletonList<>();
        nullElementList.set(0, null);
        List<String> sub = nullElementList.subList(0, 1);
        assertEquals(1, sub.size());
        assertNull(sub.get(0), "The singleton list should contain the null element");
    }

    @Test
    void nullElementList_subListZeroZero_returnsEmpty() {
        SingletonList<String> nullElementList = new SingletonList<>();
        nullElementList.set(0, null);
        List<String> sub = nullElementList.subList(0, 0);
        assertTrue(sub.isEmpty(), "subList(0,0) should still be empty even after setting null");
    }

    @Test
    void emptyList_subListExtremeIndices_returnsEmpty() {
        List<String> sub = emptyList.subList(Integer.MAX_VALUE, Integer.MAX_VALUE);
        assertTrue(sub.isEmpty(), "Any indices on an uninitialized list must return an empty mutable list");
    }

    @Test
    void emptyList_subListZeroZero_mutableAddIncreasesSize() {
        List<String> sub = emptyList.subList(0, 0);
        assertTrue(sub.isEmpty(), "Initially empty");
        sub.add("new");
        assertEquals(1, sub.size(), "The empty list returned by subList(0,0) must be mutable");
    }

    @Test
    void initializedList_subListEqualNonZeroIndices_throws() {
        assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(2, 2), "Equal non‑zero indices must throw");
    }

    @Test
    void initializedList_subListFromGreaterThanTo_throws() {
        assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(5, 3), "fromIndex > toIndex must throw");
    }

    @Test
    void initializedList_subListNegativeIndices_throws() {
        assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(-5, -5), "Negative indices must throw");
    }

    @Test
    void initializedList_subListExtremeIndices_throws() {
        assertAll(() -> assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(Integer.MAX_VALUE, Integer.MAX_VALUE), "MAX_VALUE indices must throw"), () -> assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(Integer.MIN_VALUE, Integer.MIN_VALUE), "MIN_VALUE indices must throw"));
    }

    @Test
    void initializedSingleton_subListSizeAndEmptiness() {
        List<String> sub = initializedList.subList(0, 1);
        assertEquals(1, sub.size(), "Singleton subList must report size 1");
        assertFalse(sub.isEmpty(), "Singleton subList must not be empty");
    }

    @Test
    void initializedSingleton_subListToArrayContent() {
        List<String> sub = initializedList.subList(0, 1);
        Object[] arr = sub.toArray();
        assertArrayEquals(new Object[] { "foo" }, arr, "toArray should contain the sole element");
    }

    @Test
    void initializedSingleton_subListIteratorBehavior() {
        List<String> sub = initializedList.subList(0, 1);
        Iterator<String> it = sub.iterator();
        assertTrue(it.hasNext(), "Iterator should have next for the element");
        assertEquals("foo", it.next(), "First next() must return the stored element");
        assertFalse(it.hasNext(), "Iterator must be exhausted after one element");
        assertThrows(NoSuchElementException.class, it::next, "Further next() calls must throw");
    }

    @Test
    void initializedSingleton_subListImmutability_addThrows() {
        List<String> sub = initializedList.subList(0, 1);
        assertThrows(UnsupportedOperationException.class, () -> sub.add("another"), "Adding to the singleton list must throw");
    }

    @Test
    void initializedSingleton_subListImmutability_removeThrows() {
        List<String> sub = initializedList.subList(0, 1);
        assertThrows(UnsupportedOperationException.class, () -> sub.remove(0), "Removing from the singleton list must throw");
    }

    @Test
    void initializedSingleton_subListImmutability_setThrows() {
        List<String> sub = initializedList.subList(0, 1);
        assertThrows(UnsupportedOperationException.class, () -> sub.set(0, "bar"), "Setting a value on the singleton list must throw");
    }

    @Test
    void initializedSingleton_subListImmutability_clearThrows() {
        List<String> sub = initializedList.subList(0, 1);
        assertThrows(UnsupportedOperationException.class, sub::clear, "clear() on the singleton list must throw");
    }

    @Test
    void emptySubList_instancesAreIndependent() {
        List<String> first = emptyList.subList(0, 0);
        List<String> second = emptyList.subList(0, 0);
        first.add("x");
        assertEquals(1, first.size(), "First list should contain the added element");
        assertEquals(0, second.size(), "Second list must remain empty, proving distinct instances");
    }

    @ParameterizedTest(name = "{index}: subList({0},{1}) throws")
    @MethodSource("invalidIndexProvider")
    void subList_invalidIndices_throwsIndexOutOfBounds(int from, int to) {
        assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(from, to), () -> "subList(" + from + "," + to + ") must throw IndexOutOfBoundsException");
    }

    @Test
    void uninitializedList_extremeIndicesReturnEmpty() {
        List<String> sub = uninitializedList.subList(Integer.MAX_VALUE, Integer.MAX_VALUE);
        assertTrue(sub.isEmpty(), "Extreme indices on an uninitialized list must return an empty list");
    }

    @Test
    void initializedList_invalidEqualNonZeroIndicesThrow() {
        assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(2, 2), "Equal non‑zero indices must throw");
    }

    @Test
    void initializedList_negativeBothIndicesThrow() {
        assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(-5, -5), "Both negative indices must throw");
    }

    @Test
    void initializedList_extremeIndicesThrow() {
        assertAll(() -> assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(Integer.MAX_VALUE, Integer.MAX_VALUE), "MAX_VALUE indices must throw"), () -> assertThrows(IndexOutOfBoundsException.class, () -> initializedList.subList(Integer.MIN_VALUE, Integer.MIN_VALUE), "MIN_VALUE indices must throw"));
    }
}
