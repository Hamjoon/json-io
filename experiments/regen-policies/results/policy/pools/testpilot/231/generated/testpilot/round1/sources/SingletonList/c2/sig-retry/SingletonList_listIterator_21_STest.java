package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import java.util.ListIterator;
import static org.junit.Assert.*;

public class SingletonList_listIterator_21_STest {

    @Test
    public void testListIterator() {
        // Arrange: create a SingletonList with a known element
        String element = "singleton";
        SingletonList<String> list = new SingletonList<>(element);

        // Act: obtain a ListIterator from the list
        ListIterator<String> it = list.listIterator();

        // Assert: initial state of the iterator
        assertTrue("Iterator should have a next element initially", it.hasNext());
        assertFalse("Iterator should not have a previous element initially", it.hasPrevious());
        assertEquals("nextIndex should be 0 before iteration", 0, it.nextIndex());
        assertEquals("previousIndex should be -1 before iteration", -1, it.previousIndex());

        // Retrieve the element
        String next = it.next();
        assertEquals("The element returned by next() must match the stored element", element, next);

        // After moving forward, iterator should be at the end
        assertFalse("Iterator should not have a next element after consuming the sole element", it.hasNext());
        assertTrue("Iterator should have a previous element after consuming the sole element", it.hasPrevious());
        assertEquals("nextIndex should be 1 after iteration", 1, it.nextIndex());
        assertEquals("previousIndex should be 0 after iteration", 0, it.previousIndex());

        // Move back to the element
        String prev = it.previous();
        assertEquals("The element returned by previous() must match the stored element", element, prev);

        // Verify that remove, set, and add are unsupported (or illegal in this iterator)
        try {
            it.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            it.set("new");
            fail("set() should throw UnsupportedOperationException or IllegalStateException");
        } catch (UnsupportedOperationException | IllegalStateException ignored) {
        }

        try {
            it.add("new");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
