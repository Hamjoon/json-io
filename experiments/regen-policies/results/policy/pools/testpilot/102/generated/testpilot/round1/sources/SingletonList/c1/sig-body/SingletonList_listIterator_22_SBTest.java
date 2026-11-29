package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;

public class SingletonList_listIterator_22_SBTest {

    @Test
    public void testListIterator() {
        // Create a SingletonList with an initial element
        SingletonList<String> list = new SingletonList<>("first");

        // ---------- iterator starting at index 0 ----------
        ListIterator<String> it0 = list.listIterator(0);

        // initial state
        assertTrue("hasNext should be true at start", it0.hasNext());
        assertFalse("hasPrevious should be false at start", it0.hasPrevious());
        assertEquals("nextIndex should be 0 at start", 0, it0.nextIndex());
        assertEquals("previousIndex should be -1 at start", -1, it0.previousIndex());

        // next() returns the element and moves cursor forward
        assertEquals("next() should return the stored element", "first", it0.next());

        // state after next()
        assertFalse("hasNext should be false after next()", it0.hasNext());
        assertTrue("hasPrevious should be true after next()", it0.hasPrevious());
        assertEquals("nextIndex should be 1 after next()", 1, it0.nextIndex());
        assertEquals("previousIndex should be 0 after next()", 0, it0.previousIndex());

        // set() should replace the stored element
        it0.set("second");
        assertEquals("element should be replaced by set()", "second", list.get(0));

        // remove() must throw UnsupportedOperationException
        try {
            it0.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // add() must throw UnsupportedOperationException
        try {
            it0.add("third");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // previous() moves cursor back and returns the element
        assertEquals("previous() should return the element after moving back", "second", it0.previous());

        // state after previous()
        assertTrue("hasNext should be true after previous()", it0.hasNext());
        assertFalse("hasPrevious should be false after previous()", it0.hasPrevious());
        assertEquals("nextIndex should be 0 after previous()", 0, it0.nextIndex());
        assertEquals("previousIndex should be -1 after previous()", -1, it0.previousIndex());

        // ---------- iterator starting at index 1 ----------
        ListIterator<String> it1 = list.listIterator(1);

        // initial state for index 1 (cursor after the element)
        assertFalse("hasNext should be false at index 1", it1.hasNext());
        assertTrue("hasPrevious should be true at index 1", it1.hasPrevious());
        assertEquals("nextIndex should be 1 at index 1", 1, it1.nextIndex());
        assertEquals("previousIndex should be 0 at index 1", 0, it1.previousIndex());

        // previous() should return the element and move cursor back
        assertEquals("previous() at index 1 should return the element", "second", it1.previous());

        // after moving back, iterator behaves like the one at index 0
        assertTrue("hasNext should be true after previous() from index 1", it1.hasNext());
        assertFalse("hasPrevious should be false after previous() from index 1", it1.hasPrevious());

        // ---------- invalid indices ----------
        try {
            list.listIterator(-1);
            fail("listIterator(-1) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            list.listIterator(2);
            fail("listIterator(2) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // When the list is uninitialized, index 1 should also be illegal.
        SingletonList<Object> empty = new SingletonList<>();
        try {
            empty.listIterator(1);
            fail("listIterator(1) on uninitialized list should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
