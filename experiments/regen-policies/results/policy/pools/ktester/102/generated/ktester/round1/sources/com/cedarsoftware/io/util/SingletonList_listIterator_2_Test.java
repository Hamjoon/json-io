package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SingletonList_listIterator_2_Test {

    // created with default constructor
    private SingletonList<String> emptyList;

    // created with an element
    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // element == UNINITIALIZED
        emptyList = new SingletonList<>();
        // element is set
        singletonList = new SingletonList<>("initial");
    }

    @Test
    void listIterator_startAtZero_WithElement_HasNextAndReturnsElement() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertTrue(it.hasNext(), "Iterator should have a next element at index 0");
        assertEquals("initial", it.next(), "next() should return the stored element");
        assertFalse(it.hasNext(), "After consuming the element, hasNext() must be false");
        // previous() should now be available
        assertTrue(it.hasPrevious(), "Iterator should have a previous element after next()");
        assertEquals("initial", it.previous(), "previous() should return the same element");
        assertEquals(0, it.nextIndex(), "nextIndex should be reset to 0 after previous()");
    }

    @Test
    void listIterator_startAtOne_WithElement_HasPreviousAndReturnsElement() {
        ListIterator<String> it = singletonList.listIterator(1);
        // At index 1 there is no next element
        assertFalse(it.hasNext(), "Iterator at index 1 must not have a next element");
        assertTrue(it.hasPrevious(), "Iterator at index 1 must have a previous element");
        assertEquals("initial", it.previous(), "previous() should return the stored element");
        assertFalse(it.hasPrevious(), "After moving back, there is no previous element");
        // moving forward again
        assertTrue(it.hasNext(), "Now iterator should have a next element again");
        assertEquals("initial", it.next(), "next() should return the element again");
    }

    @Test
    void listIterator_setElement_UpdatesUnderlyingSingletonList() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertEquals("initial", it.next());
        // set a new value – allowed only after a successful next()
        it.set("updated");
        assertEquals("updated", singletonList.get(0), "Underlying element must be updated by set()");
    }

    @Test
    void listIterator_startAtZero_EmptyList_HasNoNext() {
        ListIterator<String> it = emptyList.listIterator(0);
        assertFalse(it.hasNext(), "Empty list iterator should have no next element");
        assertThrows(NoSuchElementException.class, it::next, "next() must throw for empty list");
        assertFalse(it.hasPrevious(), "Empty list iterator should have no previous element");
        assertThrows(NoSuchElementException.class, it::previous, "previous() must throw for empty list");
    }

    @Test
    void listIterator_startAtOne_EmptyList_ThrowsIndexOutOfBounds() {
        assertThrows(IndexOutOfBoundsException.class, () -> emptyList.listIterator(1), "listIterator(1) is illegal when the element is UNINITIALIZED");
    }

    @Test
    void listIterator_negativeIndex_ThrowsIndexOutOfBounds() {
        assertAll(() -> assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(-1), "Negative index must throw IndexOutOfBoundsException"), () -> assertThrows(IndexOutOfBoundsException.class, () -> emptyList.listIterator(-5), "Negative index must throw IndexOutOfBoundsException"));
    }

    @Test
    void listIterator_indexGreaterThanOne_ThrowsIndexOutOfBounds() {
        assertAll(() -> assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(2), "Index > 1 must throw IndexOutOfBoundsException"), () -> assertThrows(IndexOutOfBoundsException.class, () -> emptyList.listIterator(3), "Index > 1 must throw IndexOutOfBoundsException"));
    }

    @Test
    void listIterator_remove_AlwaysThrowsUnsupportedOperationException() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertThrows(UnsupportedOperationException.class, it::remove);
    }

    @Test
    void listIterator_add_AlwaysThrowsUnsupportedOperationException() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertThrows(UnsupportedOperationException.class, () -> it.add("new"));
    }

    @ParameterizedTest(name = "listIterator({0}) on empty list should {1}")
    @CsvSource({ // valid: index 0 always allowed
    "0, success", // invalid: index 1 on empty list -> IOBE
    "1, iobe", // negative indexes
    "-1, iobe", "-5, iobe", "-2147483648, iobe", // indexes > 1
    "2, iobe", "3, iobe", "2147483647, iobe" })
    void listIterator_initialIndexValidation_edge(int index, String expectation) {
        if ("success".equals(expectation)) {
            // Should return a ListIterator without throwing
            assertDoesNotThrow(() -> {
                ListIterator<String> it = emptyList.listIterator(index);
                assertNotNull(it, "Iterator must not be null for index " + index);
            });
        } else {
            assertThrows(IndexOutOfBoundsException.class, () -> emptyList.listIterator(index), "Index " + index + " must throw IndexOutOfBoundsException");
        }
    }

    @ParameterizedTest(name = "listIterator({0}) on singleton list should {1}")
    @CsvSource({ // valid cases
    "0, success", "1, success", // invalid cases
    "-1, iobe", "2, iobe", "3, iobe", "2147483647, iobe" })
    void listIterator_initialIndexValidation_onSingleton(int index, String expectation) {
        if ("success".equals(expectation)) {
            assertDoesNotThrow(() -> {
                ListIterator<String> it = singletonList.listIterator(index);
                assertNotNull(it, "Iterator must not be null for index " + index);
            });
        } else {
            assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(index), "Index " + index + " must throw IndexOutOfBoundsException");
        }
    }

    @Test
    void listIterator_default_noIndex_EmptyList() {
        // The default iterator should behave like listIterator(0) even when empty
        ListIterator<String> it = emptyList.listIterator();
        assertFalse(it.hasNext(), "Default iterator on empty list must have no next");
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void listIterator_default_noIndex_NonEmptyList() {
        ListIterator<String> it = singletonList.listIterator();
        assertTrue(it.hasNext(), "Default iterator on non‑empty list must have a next element");
        assertEquals("initial", it.next(), "next() should return the stored element");
    }

    @Test
    void listIterator_hasNext_and_next_NonEmpty_StartAtZero() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertTrue(it.hasNext(), "hasNext() should be true before consuming element");
        assertEquals("initial", it.next(), "next() must return the stored element");
        assertFalse(it.hasNext(), "hasNext() must be false after element is consumed");
        assertThrows(NoSuchElementException.class, it::next, "Further next() must throw");
    }

    @Test
    void listIterator_hasNext_and_next_Empty_StartAtZero() {
        ListIterator<String> it = emptyList.listIterator(0);
        assertFalse(it.hasNext(), "Empty list iterator must report no next");
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void listIterator_hasNext_and_next_StartAtOne_AlwaysFalse() {
        ListIterator<String> it = singletonList.listIterator(1);
        assertFalse(it.hasNext(), "Iterator starting at 1 must never have next");
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void listIterator_hasPrevious_and_previous_NonEmpty_StartAtZero() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertFalse(it.hasPrevious(), "Initially hasPrevious() must be false");
        assertThrows(NoSuchElementException.class, it::previous);
        // move forward
        it.next();
        assertTrue(it.hasPrevious(), "After next(), hasPrevious() must be true");
        assertEquals("initial", it.previous(), "previous() must return the element");
        assertFalse(it.hasPrevious(), "After moving back, hasPrevious() must be false again");
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void listIterator_hasPrevious_and_previous_NonEmpty_StartAtOne() {
        ListIterator<String> it = singletonList.listIterator(1);
        assertTrue(it.hasPrevious(), "Iterator at 1 must have previous");
        assertEquals("initial", it.previous(), "previous() returns the element");
        assertFalse(it.hasPrevious(), "After moving back, hasPrevious() must be false");
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void listIterator_hasPrevious_and_previous_Empty_StartAtZero() {
        ListIterator<String> it = emptyList.listIterator(0);
        assertFalse(it.hasPrevious(), "Empty iterator must have no previous");
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void listIterator_nextAndPreviousIndex_TypicalTraversal() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertEquals(0, it.nextIndex(), "Initial nextIndex should be 0");
        assertEquals(-1, it.previousIndex(), "Initial previousIndex should be -1");
        // move to cursor 1
        it.next();
        assertEquals(1, it.nextIndex(), "After next(), nextIndex should be 1");
        assertEquals(0, it.previousIndex(), "After next(), previousIndex should be 0");
        // back to cursor 0
        it.previous();
        assertEquals(0, it.nextIndex(), "After previous(), nextIndex should be 0");
        assertEquals(-1, it.previousIndex(), "After previous(), previousIndex should be -1");
    }

    @Test
    void listIterator_set_behavior_BeforeNext_ThrowsIllegalStateException() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() before next() must throw IllegalStateException");
    }

    @Test
    void listIterator_set_behavior_AfterNext_UpdatesElement() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertEquals("initial", it.next());
        it.set("updated");
        assertEquals("updated", singletonList.get(0), "Element must be updated after set()");
    }

    @Test
    void listIterator_set_behavior_AfterPrevious_ThrowsIllegalStateException() {
        ListIterator<String> it = singletonList.listIterator(1);
        // cursor back to 0
        assertEquals("initial", it.previous());
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() after moving back to index 0 must throw IllegalStateException");
    }

    @Test
    void listIterator_previous_exception_nonEmpty_StartAtZero() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertThrows(NoSuchElementException.class, it::previous, "Calling previous() before any next() must throw NoSuchElementException");
    }

    @Test
    void listIterator_next_exception_nonEmpty_startAt1() {
        ListIterator<String> it = singletonList.listIterator(1);
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on iterator created at index 1 must throw NoSuchElementException");
    }
}
