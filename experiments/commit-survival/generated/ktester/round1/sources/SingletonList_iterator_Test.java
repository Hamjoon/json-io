package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SingletonList_iterator_Test {

    private SingletonList<String> singletonList;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a SingletonList with a known element for each test.
        singletonList = new SingletonList<>("element");
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        singletonList = null;
    }

    @Test
    void iteratorReturnsSameInstanceAsListIterator() {
        Iterator<String> it = singletonList.iterator();
        ListIterator<String> listIt = singletonList.listIterator();
        // According to the implementation, iterator() delegates to listIterator().
        assertSame(listIt, it, "iterator() should return the same instance as listIterator()");
    }

    @Test
    void iteratorIteratesExactlyOneElement() {
        Iterator<String> it = singletonList.iterator();
        // The iterator should report that there is an element.
        assertTrue(it.hasNext(), "Iterator should have a next element");
        // The element returned must be the one supplied to the SingletonList.
        assertEquals("element", it.next(), "Iterator should return the stored element");
        // After the single element is consumed, there should be no more elements.
        assertFalse(it.hasNext(), "Iterator should have no more elements after one call to next()");
    }

    @Test
    void iteratorThrowsNoSuchElementExceptionWhenExhausted() {
        Iterator<String> it = singletonList.iterator();
        // Consume the sole element.
        assertEquals("element", it.next());
        // Now the iterator is exhausted; calling next() again must throw.
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an exhausted iterator should throw NoSuchElementException");
    }

    @Test
    void iteratorDoesNotSupportRemoveOperation() {
        Iterator<String> it = singletonList.iterator();
        // The iterator returned by SingletonList is a ListIterator which does not support remove.
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() should not be supported and must throw UnsupportedOperationException");
    }

    @ParameterizedTest(name = "iterator on SingletonList containing {0}")
    @ValueSource(strings = { "nonNull", "null" })
    void iteratorHandlesNullElement(String mode) {
        // Re‑initialise the list according to the parameter.
        if ("null".equals(mode)) {
            singletonList = new SingletonList<>(null);
        } else {
            singletonList = new SingletonList<>("value");
        }
        ListIterator<String> it = singletonList.listIterator();
        assertTrue(it.hasNext(), "Iterator must report a next element even when stored value is null");
        assertEquals("null".equals(mode) ? null : "value", it.next(), "Iterator should return the stored element (null or non‑null)");
        assertFalse(it.hasNext(), "After the single element, hasNext() must be false");
        assertThrows(NoSuchElementException.class, it::next, "Calling next() after exhaustion must throw NoSuchElementException");
    }

    @Test
    void iteratorRemoveContract() {
        ListIterator<String> it = singletonList.listIterator();
        // remove() before next() -> IllegalStateException
        assertThrows(IllegalStateException.class, it::remove, "remove() before next() must throw IllegalStateException");
        // Perform next() then remove()
        assertEquals("element", it.next());
        it.remove();
        // List should now be empty
        assertEquals(0, singletonList.size(), "After removal the list size must be 0");
        assertFalse(it.hasNext(), "Iterator must report no next element after removal");
        assertThrows(NoSuchElementException.class, it::next, "next() on an empty iterator must throw NoSuchElementException");
    }

    @Test
    void iteratorSetContract() {
        ListIterator<String> it = singletonList.listIterator();
        // set() before next() -> IllegalStateException
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() before next() must throw IllegalStateException");
        // next() then set()
        assertEquals("element", it.next());
        it.set("newValue");
        // Verify the underlying list now contains the new value
        assertEquals(1, singletonList.size(), "Size must remain 1 after set()");
        assertEquals("newValue", singletonList.get(0), "Element should be replaced by set()");
        // The iterator is positioned after the element; next() should now be exhausted
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void iteratorAddAfterNext() {
        ListIterator<String> it = singletonList.listIterator();
        // Move cursor past the first (and only) element
        assertEquals("element", it.next());
        // Add a new element after the cursor
        it.add("added");
        // List should now contain two elements in order: original, added
        assertEquals(2, singletonList.size(), "List size must be 2 after add()");
        assertEquals("element", singletonList.get(0));
        assertEquals("added", singletonList.get(1));
        // The iterator is positioned after the added element; calling previous() should return it
        assertTrue(it.hasPrevious());
        assertEquals("added", it.previous());
        // Calling previous again returns the original element
        assertEquals("element", it.previous());
    }

    @Test
    void iteratorAddBeforeFirstNext() {
        ListIterator<String> it = singletonList.listIterator();
        // Add before any next() – cursor is at start (index 0)
        it.add("newFirst");
        // List now: newFirst, element
        assertEquals(2, singletonList.size());
        assertEquals("newFirst", singletonList.get(0));
        assertEquals("element", singletonList.get(1));
        // Verify iteration order
        assertTrue(it.hasNext());
        // returns the element just added
        assertEquals("newFirst", it.next());
        // then the original element
        assertEquals("element", it.next());
        // After consuming both, hasPrevious() must be true and previous() returns the original element
        assertTrue(it.hasPrevious());
        assertEquals("element", it.previous());
    }

    @Test
    void iteratorIllegalRemoveAfterAddWithoutMoving() {
        ListIterator<String> it = singletonList.listIterator();
        // Add a new element at the start
        it.add("x");
        // Immediately calling remove() without a next()/previous() should fail
        assertThrows(IllegalStateException.class, it::remove, "remove() after add() without moving must throw IllegalStateException");
    }

    @Test
    void iteratorIllegalSetAfterAddWithoutMoving() {
        ListIterator<String> it = singletonList.listIterator();
        // Add a new element at the start
        it.add("x");
        // set() without an intervening next()/previous() must fail
        assertThrows(IllegalStateException.class, () -> it.set("y"), "set() after add() without moving must throw IllegalStateException");
    }

    @Test
    void iteratorPreviousNavigation() {
        ListIterator<String> it = singletonList.listIterator();
        // Initial state: no previous element
        assertFalse(it.hasPrevious(), "Initially hasPrevious() must be false");
        assertEquals(-1, it.previousIndex(), "Initially previousIndex() must be -1");
        // Move forward
        assertEquals("element", it.next());
        // After next(): previous element exists
        assertTrue(it.hasPrevious(), "After next() hasPrevious() must be true");
        assertEquals(0, it.previousIndex(), "After next() previousIndex() must be 0");
        // Move backward
        assertEquals("element", it.previous());
        // Cursor back to start
        assertFalse(it.hasPrevious(), "After previous() hasPrevious() must be false");
        assertEquals(-1, it.previousIndex(), "After previous() previousIndex() must be -1");
    }

    @Test
    void iteratorIndexMethodsNonNullElement() {
        ListIterator<String> it = singletonList.listIterator();
        // Initial indices
        assertEquals(0, it.nextIndex(), "Initial nextIndex() must be 0");
        assertEquals(-1, it.previousIndex(), "Initial previousIndex() must be -1");
        // After next()
        assertEquals("element", it.next());
        assertEquals(1, it.nextIndex(), "After next() nextIndex() must be 1");
        assertEquals(0, it.previousIndex(), "After next() previousIndex() must be 0");
        // After previous()
        assertEquals("element", it.previous());
        assertEquals(0, it.nextIndex(), "After previous() nextIndex() must be 0");
        assertEquals(-1, it.previousIndex(), "After previous() previousIndex() must be -1");
    }

    @Test
    void iteratorIndexMethodsWithNullElement() {
        // Re‑initialise with a null element
        singletonList = new SingletonList<>(null);
        ListIterator<String> it = singletonList.listIterator();
        // Initial indices
        assertEquals(0, it.nextIndex(), "Initial nextIndex() must be 0 for null element list");
        assertEquals(-1, it.previousIndex(), "Initial previousIndex() must be -1 for null element list");
        // After next()
        assertNull(it.next(), "next() should return null");
        assertEquals(1, it.nextIndex(), "After next() nextIndex() must be 1");
        assertEquals(0, it.previousIndex(), "After next() previousIndex() must be 0");
        // After previous()
        assertNull(it.previous(), "previous() should return null");
        assertEquals(0, it.nextIndex(), "After previous() nextIndex() must be 0");
        assertEquals(-1, it.previousIndex(), "After previous() previousIndex() must be -1");
    }

    @Test
    void iteratorOnEmptyListAfterRemoval() {
        // Remove the sole element to make the list empty
        ListIterator<String> remover = singletonList.listIterator();
        assertEquals("element", remover.next());
        remover.remove();
        assertEquals(0, singletonList.size(), "List should be empty after removal");
        // New iterator on the empty list
        ListIterator<String> it = singletonList.listIterator();
        assertFalse(it.hasNext(), "Empty iterator must report hasNext() == false");
        assertThrows(NoSuchElementException.class, it::next, "next() on empty iterator must throw NoSuchElementException");
        assertFalse(it.hasPrevious(), "Empty iterator must report hasPrevious() == false");
        assertThrows(NoSuchElementException.class, it::previous, "previous() on empty iterator must throw NoSuchElementException");
    }
}
