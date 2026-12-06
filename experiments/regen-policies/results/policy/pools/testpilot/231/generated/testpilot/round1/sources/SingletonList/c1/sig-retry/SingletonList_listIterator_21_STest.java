package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ListIterator;

public class SingletonList_listIterator_21_STest {

    @Test
    public void testListIterator() {
        // Create a SingletonList containing a single element
        SingletonList<Integer> list = new SingletonList<>(42);

        // Obtain a ListIterator from the list
        ListIterator<Integer> it = list.listIterator();

        // The iterator should initially have a next element
        assertTrue("Iterator should have next at start", it.hasNext());
        assertEquals("Next element should be the singleton value", Integer.valueOf(42), it.next());

        // After moving forward, there should be no further elements
        assertFalse("Iterator should have no next after the single element", it.hasNext());

        // It should now have a previous element
        assertTrue("Iterator should have previous after moving forward", it.hasPrevious());
        assertEquals("Previous element should be the singleton value", Integer.valueOf(42), it.previous());

        // After moving back to the start, indices should reflect the start position
        assertEquals("nextIndex should be 0 at the start", 0, it.nextIndex());
        assertEquals("previousIndex should be -1 at the start", -1, it.previousIndex());

        // Verify that mutation operations behave as defined by SingletonList
        it = list.listIterator();
        it.next(); // move to the element

        // remove() is unsupported
        try {
            it.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // set() is supported – it should replace the stored value
        it.set(99);
        assertEquals("After set(), the list should contain the new value", Integer.valueOf(99), list.get(0));

        // add() is unsupported
        try {
            it.add(100);
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify iterator reflects the updated value
        it = list.listIterator();
        assertTrue(it.hasNext());
        assertEquals(Integer.valueOf(99), it.next());
    }
}
