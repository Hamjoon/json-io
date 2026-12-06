package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;

public class SingletonList_listIterator_22_SBTest {

    @Test
    public void testListIterator() throws Exception {
        // Create an empty SingletonList and inject a real element via reflection
        SingletonList<String> list = new SingletonList<>();
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        elementField.set(list, "first");

        // ---------- Test valid index 0 ----------
        ListIterator<String> it0 = list.listIterator(0);
        // initial state
        assertTrue("hasNext should be true at start", it0.hasNext());
        assertFalse("hasPrevious should be false at start", it0.hasPrevious());
        assertEquals("nextIndex should be 0 at start", 0, it0.nextIndex());
        assertEquals("previousIndex should be -1 at start", -1, it0.previousIndex());

        // next() returns the element and moves cursor forward
        assertEquals("next() should return the stored element", "first", it0.next());
        assertFalse("hasNext should be false after next()", it0.hasNext());
        assertTrue("hasPrevious should be true after next()", it0.hasPrevious());
        assertEquals("nextIndex should be 1 after next()", 1, it0.nextIndex());
        assertEquals("previousIndex should be 0 after next()", 0, it0.previousIndex());

        // previous() moves cursor back and returns the element again
        assertEquals("previous() should return the stored element", "first", it0.previous());
        assertTrue("hasNext should be true after previous()", it0.hasNext());
        assertFalse("hasPrevious should be false after previous()", it0.hasPrevious());

        // set() is only allowed after a successful next()
        it0.next(); // move to after element
        it0.set("second"); // replace element
        // Verify replacement via reflection
        assertEquals("element should have been replaced by set()", "second", elementField.get(list));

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

        // set() before next() should throw IllegalStateException
        ListIterator<String> itBad = list.listIterator(0);
        try {
            itBad.set("bad");
            fail("set() before next() should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // expected
        }

        // ---------- Test valid index 1 ----------
        ListIterator<String> it1 = list.listIterator(1);
        assertFalse("hasNext should be false for index 1", it1.hasNext());
        assertTrue("hasPrevious should be true for index 1", it1.hasPrevious());
        assertEquals("nextIndex should be 1 for index 1", 1, it1.nextIndex());
        assertEquals("previousIndex should be 0 for index 1", 0, it1.previousIndex());

        // previous() should return the element
        assertEquals("previous() at index 1 should return element", "second", it1.previous());

        // ---------- Test out‑of‑bounds indices ----------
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

        // ---------- Test behavior when element is UNINITIALIZED ----------
        // Create a fresh list with no element set
        SingletonList<String> emptyList = new SingletonList<>();
        // index 0 should be allowed (cursor will be at start but hasNext false)
        ListIterator<String> emptyIt = emptyList.listIterator(0);
        assertFalse("empty list iterator should have no next", emptyIt.hasNext());
        // index 1 should be illegal because element is UNINITIALIZED
        try {
            emptyList.listIterator(1);
            fail("listIterator(1) on uninitialized element should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
