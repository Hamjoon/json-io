package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

class SingletonList_listIterator_Test {

    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a known element.
        singletonList = new SingletonList<>("element");
        // a non‑empty list with a known element for most tests
        singletonList = new SingletonList<>("alpha");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference – helps the GC and makes sure each test gets a fresh instance.
        singletonList = null;
        singletonList = null;
    }

    @Test
    void listIterator_noArgument_behaviour() {
        // given
        ListIterator<String> it = singletonList.listIterator();
        // then – iterator should start before the sole element
        assertTrue(it.hasNext(), "Iterator should have a next element");
        assertEquals("element", it.next(), "Next should return the stored element");
        assertFalse(it.hasNext(), "Iterator should not have another next element");
        assertTrue(it.hasPrevious(), "After moving forward, iterator should have a previous element");
        assertEquals("element", it.previous(), "Previous should return the stored element again");
        assertFalse(it.hasPrevious(), "Now iterator is before the first element again");
        // calling next() when no elements remain must throw NoSuchElementException
        assertThrows(NoSuchElementException.class, it::next);
        // calling previous() when at the start must also throw NoSuchElementException
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void listIterator_withIndexZero_behaviour() {
        // given
        ListIterator<String> it = singletonList.listIterator(0);
        // then – same behaviour as the no‑arg version
        assertTrue(it.hasNext());
        assertEquals("element", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void listIterator_withInvalidIndex_throwsException() {
        // index 1 is out of bounds for a list that contains exactly one element (size = 1)
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(2));
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(-1));
    }

    @Test
    void iterator_remove_beforeNext_throwsIllegalStateException() {
        ListIterator<String> it = singletonList.listIterator();
        // remove without a preceding next/previous must fail
        assertThrows(IllegalStateException.class, it::remove, "remove() before any navigation should throw IllegalStateException");
    }

    @Test
    void iterator_remove_afterNext_successfulAndLeavesListEmpty() {
        ListIterator<String> it = singletonList.listIterator();
        assertEquals("alpha", it.next(), "next() should return the stored element");
        // should delete the sole element
        it.remove();
        assertEquals(0, singletonList.size(), "List should be empty after remove()");
        assertFalse(it.hasNext(), "Iterator should report no next element after removal");
        assertFalse(it.hasPrevious(), "Iterator should report no previous element after removal");
    }

    @Test
    void iterator_remove_afterNextThenPrevious_removesElementAndEmptiesList() {
        ListIterator<String> it = singletonList.listIterator();
        assertEquals("alpha", it.next(), "Consume element with next()");
        assertEquals("alpha", it.previous(), "Move back with previous()");
        // removal after previous()
        it.remove();
        assertEquals(0, singletonList.size(), "List should be empty after remove()");
        assertFalse(it.hasNext(), "hasNext() must be false on empty list");
        assertFalse(it.hasPrevious(), "hasPrevious() must be false on empty list");
    }

    @Test
    void iterator_remove_twice_throwsIllegalStateException() {
        ListIterator<String> it = singletonList.listIterator();
        it.next();
        // first removal succeeds
        it.remove();
        assertThrows(IllegalStateException.class, it::remove, "Second remove() without intervening navigation must throw IllegalStateException");
    }

    @Test
    void iterator_set_beforeNavigation_throwsIllegalStateException() {
        ListIterator<String> it = singletonList.listIterator();
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() before any next()/previous() must throw IllegalStateException");
    }

    @Test
    void iterator_set_afterNext_throwsUnsupportedOperationException() {
        ListIterator<String> it = singletonList.listIterator();
        it.next();
        // According to the contract of SingletonList, set is not supported
        assertThrows(UnsupportedOperationException.class, () -> it.set("new"), "set() after next() should throw UnsupportedOperationException");
    }

    @Test
    void iterator_add_throwsUnsupportedOperationException() {
        ListIterator<String> it = singletonList.listIterator();
        assertThrows(UnsupportedOperationException.class, () -> it.add("extra"), "add() on the iterator must throw UnsupportedOperationException");
    }

    @Test
    void iterator_withNullElement_behaviour() {
        SingletonList<String> listWithNull = new SingletonList<>(null);
        ListIterator<String> it = listWithNull.listIterator();
        assertTrue(it.hasNext(), "Iterator should report a next element even if it is null");
        assertNull(it.next(), "next() must return null when the stored element is null");
        assertFalse(it.hasNext(), "After consuming the null element, hasNext() must be false");
        assertThrows(NoSuchElementException.class, it::next, "Subsequent next() must throw NoSuchElementException");
    }

    @Test
    void iterator_onEmptyList_behaviour() {
        // clear the list to make it empty
        singletonList.clear();
        assertEquals(0, singletonList.size(), "List should be empty after clear()");
        ListIterator<String> it = singletonList.listIterator();
        assertFalse(it.hasNext(), "Empty iterator must report hasNext() == false");
        assertFalse(it.hasPrevious(), "Empty iterator must report hasPrevious() == false");
        assertThrows(NoSuchElementException.class, it::next, "next() on empty iterator must throw NoSuchElementException");
        assertThrows(NoSuchElementException.class, it::previous, "previous() on empty iterator must throw NoSuchElementException");
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, 1 })
    void listIterator_int_startPositions_behaviour(int startIndex) {
        ListIterator<String> it = singletonList.listIterator(startIndex);
        if (startIndex == 0) {
            // before the element
            assertTrue(it.hasNext(), "At index 0, iterator should have a next element");
            assertFalse(it.hasPrevious(), "At index 0, iterator should not have a previous element");
            assertEquals("alpha", it.next(), "next() should return the element");
            assertTrue(it.hasPrevious(), "After next(), previous element should be available");
            assertEquals("alpha", it.previous(), "previous() should return the same element");
            assertFalse(it.hasPrevious(), "Now iterator is before first element again");
        } else {
            // start after the sole element
            assertFalse(it.hasNext(), "At index 1 (size), iterator should have no next element");
            assertTrue(it.hasPrevious(), "At index 1, iterator should have a previous element");
            assertEquals("alpha", it.previous(), "previous() should return the element");
            assertTrue(it.hasNext(), "After previous(), next element should be available");
            assertEquals("alpha", it.next(), "next() should return the same element again");
            assertFalse(it.hasNext(), "Now iterator is after the last element again");
        }
    }

    @Test
    void listIterator_int_invalidNegativeIndex_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(-1));
    }

    @Test
    void listIterator_int_invalidTooLargeIndex_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(2));
    }

    @Test
    void listIterator_int_onEmptyList_indexZero_behaviour() {
        singletonList.clear();
        ListIterator<String> it = singletonList.listIterator(0);
        assertFalse(it.hasNext(), "Empty list iterator should have no next");
        assertFalse(it.hasPrevious(), "Empty list iterator should have no previous");
        assertThrows(NoSuchElementException.class, it::next);
        assertThrows(NoSuchElementException.class, it::previous);
    }

    @Test
    void listIterator_int_onEmptyList_indexOne_throwsIndexOutOfBoundsException() {
        singletonList.clear();
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(1));
    }

    @Test
    void iterator_detectsConcurrentModification_afterClear() {
        ListIterator<String> it = singletonList.listIterator();
        // modify the underlying list directly
        singletonList.clear();
        // The iterator should notice the structural change
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must throw ConcurrentModificationException after concurrent clear()");
        assertThrows(ConcurrentModificationException.class, it::previous, "Iterator must throw ConcurrentModificationException after concurrent clear()");
    }

    @Test
    void iterator_consistencyAfterExternalClear_withoutCMException() {
        // Some implementations may simply report empty after clear without throwing CM.
        // This test asserts the logical outcome regardless of exception type.
        ListIterator<String> it = singletonList.listIterator();
        singletonList.clear();
        // Accept either a CM exception or normal empty‑iterator behaviour.
        try {
            it.next();
            fail("Expected either NoSuchElementException or ConcurrentModificationException after clear()");
        } catch (NoSuchElementException ignored) {
            // acceptable outcome
        } catch (ConcurrentModificationException ignored) {
            // acceptable outcome
        }
    }

    @Test
    void iterator_removeAfterSuccessfulRemove_thenSet_throwsIllegalStateException() {
        ListIterator<String> it = singletonList.listIterator();
        it.next();
        // list becomes empty
        it.remove();
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() after a successful remove() must throw IllegalStateException");
    }
}
