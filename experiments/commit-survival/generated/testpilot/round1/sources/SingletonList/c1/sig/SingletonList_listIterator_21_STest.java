package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.UnsupportedOperationException;

public class SingletonList_listIterator_21_STest {

    @Test
    public void testListIterator() {
        // Arrange: a singleton list with a known element
        String element = "single";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: obtain a list iterator
        ListIterator<String> it = list.listIterator();

        // Assert: iterator starts before the first (and only) element
        assertTrue("hasNext should be true at start", it.hasNext());
        assertFalse("hasPrevious should be false at start", it.hasPrevious());
        assertEquals("nextIndex should be 0 at start", 0, it.nextIndex());
        assertEquals("previousIndex should be -1 at start", -1, it.previousIndex());

        // Retrieve the element
        String next = it.next();
        assertEquals("next() should return the stored element", element, next);
        assertFalse("hasNext should be false after consuming the element", it.hasNext());
        assertTrue("hasPrevious should be true after consuming the element", it.hasPrevious());
        assertEquals("nextIndex should be 1 after consuming the element", 1, it.nextIndex());
        assertEquals("previousIndex should be 0 after consuming the element", 0, it.previousIndex());

        // Move back to the element
        String prev = it.previous();
        assertEquals("previous() should return the same element", element, prev);
        assertTrue("hasNext should be true after moving back", it.hasNext());
        assertFalse("hasPrevious should be false after moving back to start", it.hasPrevious());
        assertEquals("nextIndex should be 0 after moving back", 0, it.nextIndex());
        assertEquals("previousIndex should be -1 after moving back", -1, it.previousIndex());

        // Verify that unsupported operations throw the correct exception
        try {
            it.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.set("new");
            fail("set() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            it.add("new");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that calling next() when no element remains throws NoSuchElementException
        it.next(); // move to the element again
        assertFalse("hasNext should be false before final next()", it.hasNext());
        try {
            it.next();
            fail("next() when no element should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Verify that calling previous() when at start throws NoSuchElementException
        it = list.listIterator(); // reset iterator to start
        assertFalse("hasPrevious should be false at start", it.hasPrevious());
        try {
            it.previous();
            fail("previous() at start should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
