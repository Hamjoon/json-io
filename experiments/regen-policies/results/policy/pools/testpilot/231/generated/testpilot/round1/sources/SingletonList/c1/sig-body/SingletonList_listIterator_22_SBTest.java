package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;

import java.util.ListIterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class SingletonList_listIterator_22_SBTest {

    @Test
    public void testListIterator() {
        // Create a SingletonList with an initialized element
        SingletonList<String> list = new SingletonList<>("foo");

        // ---------- index 0 iterator ----------
        ListIterator<String> it0 = list.listIterator(0);

        // initial state
        assertTrue("hasNext should be true at start", it0.hasNext());
        assertEquals("next should return the element", "foo", it0.next());

        // after next()
        assertFalse("hasNext should be false after consuming element", it0.hasNext());
        assertTrue("hasPrevious should be true after next()", it0.hasPrevious());
        assertEquals("nextIndex should be 1 after next()", 1, it0.nextIndex());
        assertEquals("previousIndex should be 0 after next()", 0, it0.previousIndex());

        // previous()
        assertEquals("previous should return the element again", "foo", it0.previous());
        assertFalse("hasPrevious should be false after moving back", it0.hasPrevious());
        assertEquals("nextIndex should be 0 after previous()", 0, it0.nextIndex());
        assertEquals("previousIndex should be -1 after previous()", -1, it0.previousIndex());

        // set() works only after a successful next()
        ListIterator<String> itSet = list.listIterator(0);
        itSet.next(); // move cursor to 1
        itSet.set("bar");
        assertEquals("Element should be updated to 'bar' after set()", "bar", list.get(0));

        // set() before next() should throw IllegalStateException
        ListIterator<String> itIllegalSet = list.listIterator(0);
        try {
            itIllegalSet.set("baz");
            fail("Expected IllegalStateException when calling set() before next()");
        } catch (IllegalStateException ignored) {
        }

        // remove() is unsupported
        try {
            it0.remove();
            fail("Expected UnsupportedOperationException from remove()");
        } catch (UnsupportedOperationException ignored) {
        }

        // add() is unsupported
        try {
            it0.add("x");
            fail("Expected UnsupportedOperationException from add()");
        } catch (UnsupportedOperationException ignored) {
        }

        // ---------- index 1 iterator (element is initialized) ----------
        ListIterator<String> it1 = list.listIterator(1);
        assertFalse("hasNext should be false at index 1", it1.hasNext());
        assertTrue("hasPrevious should be true at index 1", it1.hasPrevious());
        assertEquals("previous should return the element", "bar", it1.previous());
        assertEquals("nextIndex should be 0 after previous()", 0, it1.nextIndex());
        assertEquals("previousIndex should be -1 after previous()", -1, it1.previousIndex());

        // ---------- out‑of‑bounds indices ----------
        try {
            list.listIterator(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException ignored) {
        }

        try {
            list.listIterator(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }
}
