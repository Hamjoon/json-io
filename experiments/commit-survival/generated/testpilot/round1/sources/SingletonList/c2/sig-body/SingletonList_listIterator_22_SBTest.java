package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;

import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.IndexOutOfBoundsException;

import static org.junit.Assert.*;

public class SingletonList_listIterator_22_SBTest {

    @Test
    public void testListIterator() {
        // ---------- non‑empty SingletonList ----------
        SingletonList<String> list = new SingletonList<>("alpha");

        // iterator starting at index 0
        ListIterator<String> it0 = list.listIterator(0);
        assertTrue("hasNext should be true at start", it0.hasNext());
        assertEquals("next() should return the element", "alpha", it0.next());
        assertFalse("hasNext should be false after consuming element", it0.hasNext());
        assertTrue("hasPrevious should be true after next()", it0.hasPrevious());
        assertEquals("previous() should return the element again", "alpha", it0.previous());
        assertEquals("nextIndex after moving back should be 0", 0, it0.nextIndex());
        assertEquals("previousIndex after moving back should be -1", -1, it0.previousIndex());

        // iterator starting at index 1 (after the element)
        ListIterator<String> it1 = list.listIterator(1);
        assertFalse("hasNext should be false when starting at index 1", it1.hasNext());
        assertTrue("hasPrevious should be true when starting at index 1", it1.hasPrevious());
        assertEquals("previous() should return the element", "alpha", it1.previous());
        assertTrue("hasNext should be true after moving back", it1.hasNext());
        assertEquals("next() should return the element again", "alpha", it1.next());

        // out‑of‑bounds index
        try {
            list.listIterator(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // ---------- empty SingletonList ----------
        SingletonList<String> empty = new SingletonList<>();

        // iterator at index 0 on an empty list
        ListIterator<String> emptyIt = empty.listIterator(0);
        assertFalse("Empty list iterator should have no next element", emptyIt.hasNext());
        try {
            emptyIt.next();
            fail("Expected NoSuchElementException when calling next() on empty iterator");
        } catch (NoSuchElementException ignored) {
            // expected
        }

        // index 1 on an empty list should be illegal
        try {
            empty.listIterator(1);
            fail("Expected IndexOutOfBoundsException for index 1 on empty list");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
