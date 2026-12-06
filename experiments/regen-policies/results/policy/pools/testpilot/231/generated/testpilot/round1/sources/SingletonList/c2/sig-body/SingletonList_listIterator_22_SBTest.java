package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class SingletonList_listIterator_22_SBTest {

    @Test
    public void testListIterator() {
        // Create a SingletonList with an initial element
        SingletonList<String> list = new SingletonList<>("first");

        // ---------- index 0 iterator ----------
        ListIterator<String> it0 = list.listIterator(0);

        // Initial state
        assertTrue("hasNext should be true at start", it0.hasNext());
        assertFalse("hasPrevious should be false at start", it0.hasPrevious());
        assertEquals("nextIndex should be 0 at start", 0, it0.nextIndex());
        assertEquals("previousIndex should be -1 at start", -1, it0.previousIndex());

        // Retrieve the element
        assertEquals("next() should return the stored element", "first", it0.next());

        // After next()
        assertFalse("hasNext should be false after consuming element", it0.hasNext());
        assertTrue("hasPrevious should be true after consuming element", it0.hasPrevious());
        assertEquals("nextIndex should be 1 after next()", 1, it0.nextIndex());
        assertEquals("previousIndex should be 0 after next()", 0, it0.previousIndex());

        // set() is allowed only after a successful next()
        it0.set("second");
        assertEquals("Element should be updated by set()", "second", list.get(0));

        // previous() should return the element and move cursor back
        assertEquals("previous() should return the updated element", "second", it0.previous());

        // After previous()
        assertTrue("hasNext should be true after previous()", it0.hasNext());
        assertFalse("hasPrevious should be false after moving back", it0.hasPrevious());

        // remove() is unsupported
        try {
            it0.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // add() is unsupported
        try {
            it0.add("x");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // set() before next() should fail
        ListIterator<String> itBad = list.listIterator(0);
        try {
            itBad.set("bad");
            fail("set() before next() should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected
        }

        // ---------- index 1 iterator ----------
        ListIterator<String> it1 = list.listIterator(1);
        assertFalse("hasNext should be false when starting at index 1", it1.hasNext());
        assertTrue("hasPrevious should be true when starting at index 1", it1.hasPrevious());
        assertEquals("nextIndex should be 1 at start", 1, it1.nextIndex());
        assertEquals("previousIndex should be 0 at start", 0, it1.previousIndex());

        // previous() should return the element
        assertEquals("previous() should return the element when starting at index 1", "second", it1.previous());

        // ---------- invalid index ----------
        try {
            list.listIterator(2);
            fail("listIterator(2) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
