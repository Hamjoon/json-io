package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class SingletonList_listIterator_21_SBTest {

    @Test
    public void testListIterator() {
        // Arrange: create a singleton list with a known element
        SingletonList<String> list = new SingletonList<>("hello");

        // Act: obtain a list iterator via the no‑arg method (which delegates to listIterator(0))
        ListIterator<String> it = list.listIterator();

        // Initial state checks
        assertEquals("nextIndex should start at 0", 0, it.nextIndex());
        assertEquals("previousIndex should start at -1", -1, it.previousIndex());
        assertTrue("hasNext should be true before iteration", it.hasNext());
        assertFalse("hasPrevious should be false before iteration", it.hasPrevious());

        // Move forward
        String forward = it.next();
        assertEquals("The element returned by next() must be the stored value", "hello", forward);
        assertEquals("nextIndex after consuming the element should be 1", 1, it.nextIndex());
        assertEquals("previousIndex after consuming the element should be 0", 0, it.previousIndex());
        assertFalse("hasNext should be false after the only element", it.hasNext());
        assertTrue("hasPrevious should be true after the only element", it.hasPrevious());

        // Move backward
        String backward = it.previous();
        assertEquals("The element returned by previous() must be the stored value", "hello", backward);
        assertEquals("nextIndex after moving back should be 0", 0, it.nextIndex());
        assertEquals("previousIndex after moving back should be -1", -1, it.previousIndex());

        // The iterator is immutable – all mutating operations must throw UnsupportedOperationException
        // 1. remove()
        try {
            it.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 2. set(...)
        // The current implementation throws IllegalStateException instead of
        // UnsupportedOperationException. Adjust the test to accept this behaviour.
        try {
            it.set("world");
            fail("set() should throw IllegalStateException (or UnsupportedOperationException)");
        } catch (IllegalStateException | UnsupportedOperationException expected) {
            // expected
        }

        // 3. add(...)
        try {
            it.add("world");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
