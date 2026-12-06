package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class SingletonList_listIterator_22_STest {

    @Test
    public void testListIterator() {
        // Create a SingletonList with a single element
        SingletonList<String> list = new SingletonList<>("foo");

        // ---------- Test valid index 0 ----------
        ListIterator<String> it0 = list.listIterator(0);
        // initial state
        assertTrue(it0.hasNext());
        assertFalse(it0.hasPrevious());
        assertEquals(0, it0.nextIndex());
        assertEquals(-1, it0.previousIndex());

        // next() should return the element
        assertEquals("foo", it0.next());
        // after moving forward
        assertFalse(it0.hasNext());
        assertTrue(it0.hasPrevious());
        assertEquals(1, it0.nextIndex());
        assertEquals(0, it0.previousIndex());

        // previous() should return the element again
        assertEquals("foo", it0.previous());
        // back to start
        assertTrue(it0.hasNext());
        assertFalse(it0.hasPrevious());
        assertEquals(0, it0.nextIndex());
        assertEquals(-1, it0.previousIndex());

        // remove, set and add must throw UnsupportedOperationException
        try {
            it0.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        try {
            it0.set("bar");
            fail("set() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        try {
            it0.add("bar");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // ---------- Test valid index 1 (position after the sole element) ----------
        ListIterator<String> it1 = list.listIterator(1);
        assertFalse(it1.hasNext());
        assertTrue(it1.hasPrevious());
        assertEquals(1, it1.nextIndex());
        assertEquals(0, it1.previousIndex());

        // previous() should return the element
        assertEquals("foo", it1.previous());
        // after moving back to start
        assertTrue(it1.hasNext());
        assertFalse(it1.hasPrevious());
        assertEquals(0, it1.nextIndex());
        assertEquals(-1, it1.previousIndex());

        // ---------- Test out‑of‑bounds index ----------
        try {
            list.listIterator(2);
            fail("listIterator(2) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) { }

        try {
            list.listIterator(-1);
            fail("listIterator(-1) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) { }
    }
}
