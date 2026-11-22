package com.cedarsoftware.io.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_listIterator_Test {

    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // By default we work with a non‑empty singleton list containing a single element.
        singletonList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC – not strictly required but keeps the pattern consistent
        singletonList = null;
    }

    private static Stream<SingletonList<String>> provideListsForUnsupportedRemove() {
        return Stream.of(new SingletonList<>("elem"), new SingletonList<>());
    }

    @Test
    void listIterator_defaultStartsAtZero_behaviourIsCorrect() {
        ListIterator<String> it = singletonList.listIterator();
        // Initially positioned before the first (and only) element
        assertTrue(it.hasNext(), "Iterator should have a next element at start");
        assertFalse(it.hasPrevious(), "Iterator should not have a previous element at start");
        assertEquals(0, it.nextIndex(), "nextIndex should be 0 at start");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1 at start");
        // Retrieve the element
        String value = it.next();
        assertEquals("element", value, "The element returned by next() should match the stored value");
        // After moving forward, we are after the only element
        assertFalse(it.hasNext(), "Iterator should have no next element after the sole element");
        assertTrue(it.hasPrevious(), "Iterator should have a previous element after moving forward");
        assertEquals(1, it.nextIndex(), "nextIndex should be 1 after the sole element");
        assertEquals(0, it.previousIndex(), "previousIndex should be 0 after the sole element");
        // previous() should bring us back to the element
        assertEquals("element", it.previous(), "previous() should return the element again");
        // Verify that calling next() when no element is available throws the correct exception
        assertThrows(NoSuchElementException.class, it::next, "Calling next() at end should throw NoSuchElementException");
    }

    @Test
    void listIterator_withIndexZero_behaviourMatchesDefault() {
        ListIterator<String> it = singletonList.listIterator(0);
        // The behavior should be identical to the default listIterator()
        assertTrue(it.hasNext());
        assertEquals("element", it.next());
        assertFalse(it.hasNext());
    }

    @Test
    void listIterator_withIndexOne_startsAtEnd() {
        ListIterator<String> it = singletonList.listIterator(1);
        // Positioned after the only element
        assertFalse(it.hasNext(), "Iterator at index 1 should have no next element");
        assertTrue(it.hasPrevious(), "Iterator at index 1 should have a previous element");
        assertEquals(1, it.nextIndex(), "nextIndex should be 1 when positioned after the sole element");
        assertEquals(0, it.previousIndex(), "previousIndex should be 0 when positioned after the sole element");
        // previous() should return the stored element
        assertEquals("element", it.previous(), "previous() should return the stored element");
        // After moving back, we are at the start again
        assertTrue(it.hasNext());
        assertEquals(0, it.nextIndex());
        assertEquals(-1, it.previousIndex());
    }

    @Test
    void listIterator_invalidNegativeIndex_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(-1), "Negative index should cause IndexOutOfBoundsException");
    }

    @Test
    void listIterator_invalidTooLargeIndex_throwsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> singletonList.listIterator(2), "Index greater than size should cause IndexOutOfBoundsException");
    }

    /**
     * Empty list iterator – default {@code listIterator()}.
     */
    @Test
    void emptyListIterator_defaultBehaviour() {
        SingletonList<String> empty = new SingletonList<>();
        ListIterator<String> it = empty.listIterator();
        assertFalse(it.hasNext(), "Empty iterator should have no next element");
        assertFalse(it.hasPrevious(), "Empty iterator should have no previous element");
        assertThrows(NoSuchElementException.class, it::next, "next() on empty iterator must throw");
        assertThrows(NoSuchElementException.class, it::previous, "previous() on empty iterator must throw");
    }

    /**
     * Empty list iterator – explicit start index 0.
     */
    @Test
    void emptyListIterator_startIndexZeroBehaviour() {
        SingletonList<String> empty = new SingletonList<>();
        ListIterator<String> it = empty.listIterator(0);
        assertFalse(it.hasNext(), "Empty iterator (index 0) should have no next element");
        assertFalse(it.hasPrevious(), "Empty iterator (index 0) should have no previous element");
        assertThrows(NoSuchElementException.class, it::next, "next() must throw");
        assertThrows(NoSuchElementException.class, it::previous, "previous() must throw");
    }

    /**
     * Empty list iterator – out‑of‑bounds start index (1) should throw.
     */
    @Test
    void emptyListIterator_startIndexOneThrows() {
        SingletonList<String> empty = new SingletonList<>();
        assertThrows(IndexOutOfBoundsException.class, () -> empty.listIterator(1), "listIterator(1) on empty list must throw IndexOutOfBoundsException");
    }

    /**
     * Parameterized test for unsupported {@code remove()} operation on the iterator.
     * Covers both empty and non‑empty singleton lists.
     */
    @ParameterizedTest
    @MethodSource("provideListsForUnsupportedRemove")
    void iterator_removeUnsupported(SingletonList<String> list) {
        ListIterator<String> it = list.listIterator(0);
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() must be unsupported for SingletonList iterator");
    }

    /**
     * Unsupported {@code set(T)} operation on the iterator.
     */
    @Test
    void iterator_setUnsupported() {
        ListIterator<String> it = singletonList.listIterator(0);
        // Move to a valid position first; set() is only allowed after a next()/previous()
        // now positioned after the element
        it.next();
        assertThrows(UnsupportedOperationException.class, () -> it.set("newElem"), "set() must be unsupported for SingletonList iterator");
    }

    /**
     * Unsupported {@code add(T)} operation on the iterator.
     */
    @Test
    void iterator_addUnsupported() {
        ListIterator<String> it = singletonList.listIterator(0);
        assertThrows(UnsupportedOperationException.class, () -> it.add("newElem"), "add() must be unsupported for SingletonList iterator");
    }
}