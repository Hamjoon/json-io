package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;

public class SingletonList_listIterator_21_SBTest {

    @Test
    public void testListIterator() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("only");

        // Obtain the iterator via the no‑arg listIterator() method
        ListIterator<String> it = list.listIterator();

        // Initial state
        assertTrue("Iterator should have a next element at start", it.hasNext());
        assertFalse("Iterator should not have a previous element at start", it.hasPrevious());
        assertEquals("nextIndex should be 0 before iteration", 0, it.nextIndex());
        assertEquals("previousIndex should be -1 before iteration", -1, it.previousIndex());

        // Retrieve the element
        String next = it.next();
        assertEquals("The element returned by next() must match the stored value", "only", next);

        // State after moving forward once
        assertFalse("Iterator should have no further next elements", it.hasNext());
        assertTrue("Iterator should now have a previous element", it.hasPrevious());
        assertEquals("nextIndex should be 1 after consuming the element", 1, it.nextIndex());
        assertEquals("previousIndex should be 0 after consuming the element", 0, it.previousIndex());

        // Move backwards
        String prev = it.previous();
        assertEquals("The element returned by previous() must match the stored value", "only", prev);

        // State after moving back to the start
        assertTrue("Iterator should have a next element after moving back", it.hasNext());
        assertFalse("Iterator should not have a previous element after moving back", it.hasPrevious());
        assertEquals("nextIndex should be 0 after moving back", 0, it.nextIndex());
        assertEquals("previousIndex should be -1 after moving back", -1, it.previousIndex());

        // Verify that remove() is unsupported
        try {
            it.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that set() throws IllegalStateException (as per current implementation)
        try {
            it.set("new");
            fail("set() should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected
        }

        // Verify that add() is unsupported
        try {
            it.add("new");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that calling next() when no element is available throws NoSuchElementException
        it.next(); // move to the only element
        try {
            it.next();
            fail("Calling next() beyond the end should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }

        // Verify that calling previous() when at the start throws NoSuchElementException
        it.previous(); // move back to start
        try {
            it.previous();
            fail("Calling previous() before the start should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
