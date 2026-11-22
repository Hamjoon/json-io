package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class SingletonList_listIterator_2_Test {

    private SingletonList<String> listWithElement;

    private SingletonList<String> emptyList;

    @BeforeEach
    void setupBeforeEach() {
        listWithElement = new SingletonList<>("first");
        // element stays UNINITIALIZED
        emptyList = new SingletonList<>();
    }

    /**
     * Provides the index values used by the parameterized tests below.
     */
    static Stream<Integer> indexProvider() {
        return Stream.of(0, 1);
    }

    @Test
    void listIterator_startIndexZero_withInitializedElement_behavesCorrectly() {
        ListIterator<String> it = listWithElement.listIterator(0);
        // initially there is a next element
        assertTrue(it.hasNext());
        assertEquals("first", it.next());
        // after next, cursor moves to 1
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        // previous should return the same element and move cursor back
        assertEquals("first", it.previous());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
    }

    @Test
    void listIterator_startIndexOne_withInitializedElement_hasOnlyPrevious() {
        ListIterator<String> it = listWithElement.listIterator(1);
        // cursor is already after the element
        assertFalse(it.hasNext());
        assertTrue(it.hasPrevious());
        assertEquals(1, it.nextIndex());
        assertEquals(0, it.previousIndex());
        // next() should fail
        assertThrows(NoSuchElementException.class, it::next);
        // previous() returns the element and moves cursor back
        assertEquals("first", it.previous());
        assertTrue(it.hasNext());
        assertFalse(it.hasPrevious());
    }

    @Test
    void listIterator_startIndexOne_withUninitializedElement_throwsIndexOutOfBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> emptyList.listIterator(1));
    }

    @Test
    void listIterator_negativeIndex_throwsIndexOutOfBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> listWithElement.listIterator(-1));
    }

    @Test
    void iterator_remove_isUnsupported() {
        ListIterator<String> it = listWithElement.listIterator(0);
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void iterator_add_isUnsupported() {
        ListIterator<String> it = listWithElement.listIterator(0);
        assertThrows(UnsupportedOperationException.class, () -> it.add("new"));
    }

    @Test
    void iterator_set_validAfterNext_updatesElement() {
        ListIterator<String> it = listWithElement.listIterator(0);
        // move cursor to 1
        assertEquals("first", it.next());
        // allowed only when cursor == 1
        it.set("second");
        assertEquals("second", listWithElement.get(0));
    }

    @Test
    void iterator_set_withoutNext_throwsIllegalStateException() {
        ListIterator<String> it = listWithElement.listIterator(0);
        assertThrows(IllegalStateException.class, () -> it.set("new"));
    }

    @Test
    void iterator_previous_withoutCallingNext_throwsNoSuchElementException() {
        ListIterator<String> it = listWithElement.listIterator(0);
        assertThrows(NoSuchElementException.class, it::previous);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listIterator_emptyList_index0_behavesAsEmptyIterator() {
        // Create iterator at index 0 on an empty list
        ListIterator<String> it = emptyList.listIterator(0);
        // No element is present
        assertFalse(it.hasNext(), "hasNext() should be false for empty list");
        assertFalse(it.hasPrevious(), "hasPrevious() should be false for empty list");
        assertEquals(0, it.nextIndex(), "nextIndex() should be 0");
        assertEquals(-1, it.previousIndex(), "previousIndex() should be -1");
        // next() and previous() must throw
        assertThrows(NoSuchElementException.class, it::next, "next() must throw on empty iterator");
        assertThrows(NoSuchElementException.class, it::previous, "previous() must throw on empty iterator");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listIterator_emptyList_index1_throwsIndexOutOfBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> emptyList.listIterator(1), "listIterator(1) on an empty SingletonList must throw IOBE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listIterator_withElement_index0_basicTraversal() {
        ListIterator<String> it = listWithElement.listIterator(0);
        // Initial state – element is available forward
        assertTrue(it.hasNext(), "hasNext() should be true before first next()");
        assertEquals("first", it.next(), "first next() should return stored element");
        assertFalse(it.hasNext(), "hasNext() should be false after consuming element");
        assertTrue(it.hasPrevious(), "hasPrevious() should be true after next()");
        assertEquals(1, it.nextIndex(), "nextIndex() should be 1 after next()");
        assertEquals(0, it.previousIndex(), "previousIndex() should be 0 after next()");
        // Move back
        assertEquals("first", it.previous(), "previous() should return the same element");
        assertTrue(it.hasNext(), "hasNext() should be true after previous()");
        assertFalse(it.hasPrevious(), "hasPrevious() should be false after moving back to start");
        assertEquals(0, it.nextIndex(), "nextIndex() should be 0 after previous()");
        assertEquals(-1, it.previousIndex(), "previousIndex() should be -1 after previous()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listIterator_withElement_index1_basicTraversal() {
        ListIterator<String> it = listWithElement.listIterator(1);
        // Starting after the element – only previous is possible
        assertFalse(it.hasNext(), "hasNext() must be false when starting at index 1");
        assertTrue(it.hasPrevious(), "hasPrevious() must be true when starting at index 1");
        assertEquals(1, it.nextIndex(), "nextIndex() should be 1 at start");
        assertEquals(0, it.previousIndex(), "previousIndex() should be 0 at start");
        // next() must fail
        assertThrows(NoSuchElementException.class, it::next, "next() must throw when cursor is after the element");
        // Move back
        assertEquals("first", it.previous(), "previous() should return the stored element");
        assertTrue(it.hasNext(), "hasNext() should be true after previous()");
        assertFalse(it.hasPrevious(), "hasPrevious() should be false after moving cursor to start");
        assertEquals(0, it.nextIndex(), "nextIndex() should be 0 after previous()");
        assertEquals(-1, it.previousIndex(), "previousIndex() should be -1 after previous()");
        // Move forward again
        assertEquals("first", it.next(), "next() should return the element again");
        assertFalse(it.hasNext(), "hasNext() should be false after second next()");
        assertTrue(it.hasPrevious(), "hasPrevious() should be true after second next()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listIterator_setAfterNext_replacesElement() {
        ListIterator<String> it = listWithElement.listIterator(0);
        assertEquals("first", it.next(), "next() moves cursor to 1");
        // allowed because cursor == 1
        it.set("second");
        assertEquals("second", listWithElement.get(0), "element should be replaced by set()");
        // Verify that the iterator now sees the new value
        it = listWithElement.listIterator(0);
        assertEquals("second", it.next(), "next() should now return the new element");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listIterator_setWithoutNext_throwsIllegalState() {
        ListIterator<String> it = listWithElement.listIterator(0);
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() before any next() must throw IllegalStateException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listIterator_remove_throwsUnsupported() {
        ListIterator<String> it = listWithElement.listIterator(0);
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() must be unsupported");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listIterator_add_throwsUnsupported() {
        ListIterator<String> it = listWithElement.listIterator(0);
        assertThrows(UnsupportedOperationException.class, () -> it.add("new"), "add() must be unsupported");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void listIterator_nextIndex_previousIndex_sequence() {
        ListIterator<String> it = listWithElement.listIterator(0);
        // Initial indices
        assertEquals(0, it.nextIndex(), "Initial nextIndex should be 0");
        assertEquals(-1, it.previousIndex(), "Initial previousIndex should be -1");
        // After next()
        it.next();
        assertEquals(1, it.nextIndex(), "After next(), nextIndex should be 1");
        assertEquals(0, it.previousIndex(), "After next(), previousIndex should be 0");
        // After previous()
        it.previous();
        assertEquals(0, it.nextIndex(), "After previous(), nextIndex should be 0");
        assertEquals(-1, it.previousIndex(), "After previous(), previousIndex should be -1");
    }

    @ParameterizedTest(name = "emptyList.listIterator({0}) throws IOBE for index 1")
    @MethodSource("indexProvider")
    void emptyList_listIterator_invalidIndex_throwsIOOB(int index) {
        if (index == 0) {
            // index 0 on empty list is valid – we test its behavior in a dedicated test.
            return;
        }
        assertThrows(IndexOutOfBoundsException.class, () -> emptyList.listIterator(index), "listIterator(" + index + ") on empty list must throw IOBE");
    }

    @ParameterizedTest(name = "listWithElement.listIterator({0}) basic state checks")
    @MethodSource("indexProvider")
    void listWithElement_listIterator_basicState(int index) {
        ListIterator<String> it = listWithElement.listIterator(index);
        if (index == 0) {
            assertTrue(it.hasNext(), "hasNext should be true at start index 0");
            assertFalse(it.hasPrevious(), "hasPrevious should be false at start index 0");
        } else {
            assertFalse(it.hasNext(), "hasNext should be false at start index 1");
            assertTrue(it.hasPrevious(), "hasPrevious should be true at start index 1");
        }
    }
}