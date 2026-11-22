package com.cedarsoftware.io.util;

import org.junit.jupiter.api.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SingletonList_listIterator_2_Test {

    @Test
    void testListIteratorIntInvalidIndices() {
        SingletonList<String> empty = new SingletonList<>();
        SingletonList<String> initialized = new SingletonList<>("value");
        // negative index
        assertThrows(IndexOutOfBoundsException.class, () -> empty.listIterator(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> initialized.listIterator(-1));
        // index > 1
        assertThrows(IndexOutOfBoundsException.class, () -> empty.listIterator(2));
        assertThrows(IndexOutOfBoundsException.class, () -> initialized.listIterator(2));
        // index == 1 on an uninitialized list is also illegal
        assertThrows(IndexOutOfBoundsException.class, () -> empty.listIterator(1));
    }

    @Test
    void testListIteratorIntOnUninitializedZero() {
        SingletonList<String> list = new SingletonList<>();
        ListIterator<String> it = list.listIterator(0);
        assertFalse(it.hasNext(), "hasNext should be false for uninitialized list");
        assertFalse(it.hasPrevious(), "hasPrevious should be false for uninitialized list");
        assertEquals(0, it.nextIndex(), "nextIndex should be 0");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1");
        assertThrows(NoSuchElementException.class, it::next, "next() must throw on empty list");
        assertThrows(NoSuchElementException.class, it::previous, "previous() must throw on empty list");
        assertThrows(IllegalStateException.class, () -> it.set("x"), "set() illegal before a next()");
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() unsupported");
        assertThrows(UnsupportedOperationException.class, () -> it.add("y"), "add() unsupported");
    }

    @Test
    void testListIteratorIntOnInitializedZero() {
        SingletonList<String> list = new SingletonList<>("foo");
        ListIterator<String> it = list.listIterator(0);
        assertTrue(it.hasNext(), "hasNext should be true at start");
        assertEquals(0, it.nextIndex(), "nextIndex should be 0 before iteration");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1 before iteration");
        // first element
        assertEquals("foo", it.next(), "next() should return the stored element");
        assertFalse(it.hasNext(), "hasNext should be false after consuming the element");
        assertTrue(it.hasPrevious(), "hasPrevious should be true after moving forward");
        assertEquals(1, it.nextIndex(), "nextIndex should be 1 after element is consumed");
        assertEquals(0, it.previousIndex(), "previousIndex should be 0 after element is consumed");
        // move back
        assertEquals("foo", it.previous(), "previous() should return the element again");
        assertTrue(it.hasNext(), "hasNext should be true after moving back");
        assertFalse(it.hasPrevious(), "hasPrevious should be false after moving back to start");
        assertEquals(0, it.nextIndex(), "nextIndex should be reset to 0");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1 after moving back to start");
        // set is allowed only after a successful next()
        // move cursor to 1
        it.next();
        it.set("bar");
        assertEquals("bar", list.get(0), "set() should replace the stored element");
        // remove and add are unsupported
        assertThrows(UnsupportedOperationException.class, it::remove);
        assertThrows(UnsupportedOperationException.class, () -> it.add("baz"));
    }

    @Test
    void testListIteratorIntOnInitializedOne() {
        SingletonList<String> list = new SingletonList<>("x");
        ListIterator<String> it = list.listIterator(1);
        assertFalse(it.hasNext(), "hasNext should be false when starting at index 1");
        assertTrue(it.hasPrevious(), "hasPrevious should be true when starting at index 1");
        assertEquals(1, it.nextIndex(), "nextIndex should be 1");
        assertEquals(0, it.previousIndex(), "previousIndex should be 0");
        // previous should return the element
        assertEquals("x", it.previous(), "previous() should return the stored element");
        assertTrue(it.hasNext(), "hasNext should become true after previous()");
        assertFalse(it.hasPrevious(), "hasPrevious should become false after moving back to start");
        assertEquals(0, it.nextIndex(), "nextIndex should be 0 after previous()");
        assertEquals(-1, it.previousIndex(), "previousIndex should be -1 after previous()");
        // next now works again
        assertEquals("x", it.next(), "next() should return the element again");
        assertFalse(it.hasNext(), "hasNext should be false after consuming element again");
        // set should be allowed because cursor is now 1
        it.set("y");
        assertEquals("y", list.get(0), "set() should have updated the element");
    }

    @Test
    void testListIteratorIntSetIllegalState() {
        SingletonList<String> list = new SingletonList<>("z");
        // start at 0, set without calling next()
        ListIterator<String> it = list.listIterator(0);
        assertThrows(IllegalStateException.class, () -> it.set("new"), "set() must throw IllegalStateException when cursor != 1");
        // start at 1, set is legal (cursor == 1)
        ListIterator<String> it2 = list.listIterator(1);
        // we have not called next(), but cursor is already 1, so set should be legal
        it2.set("new2");
        assertEquals("new2", list.get(0));
    }

    /**
     * Specific test for the edge case where index == 1 on an
     * uninitialized list (the only situation where index 1 is illegal).
     */
    @Test
    void testListIteratorIntIndexOneOnUninitialized() {
        SingletonList<String> empty = new SingletonList<>();
        assertThrows(IndexOutOfBoundsException.class, () -> empty.listIterator(1), "Index 1 on an empty SingletonList must be illegal");
    }

    @Test
    void testListIteratorIntUnsupportedOperations() {
        SingletonList<String> list = new SingletonList<>("alpha");
        ListIterator<String> it = list.listIterator(0);
        assertThrows(UnsupportedOperationException.class, it::remove, "remove() must be unsupported");
        assertThrows(UnsupportedOperationException.class, () -> it.add("beta"), "add() must be unsupported");
    }

    @Test
    void testListIteratorIntNextNoElement() {
        SingletonList<String> empty = new SingletonList<>();
        ListIterator<String> it = empty.listIterator(0);
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on iterator from empty list must throw NoSuchElementException");
    }

    @Test
    void testListIteratorIntPreviousAtStart() {
        SingletonList<String> list = new SingletonList<>("value");
        ListIterator<String> it = list.listIterator(0);
        assertThrows(NoSuchElementException.class, it::previous, "Calling previous() at start (index 0) must throw NoSuchElementException");
    }
}