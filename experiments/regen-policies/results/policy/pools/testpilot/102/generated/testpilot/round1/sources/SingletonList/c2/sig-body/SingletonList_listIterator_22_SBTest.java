package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ListIterator;

import static org.junit.Assert.*;

public class SingletonList_listIterator_22_SBTest {

    @Test
    public void testListIterator() throws Exception {
        // Create an empty SingletonList and inject a concrete element via reflection.
        SingletonList<String> list = new SingletonList<>();
        Field elementField = SingletonList.class.getDeclaredField("element");
        elementField.setAccessible(true);
        elementField.set(list, "first");

        // ----- iterator starting at index 0 -----
        ListIterator<String> it0 = list.listIterator(0);

        // forward iteration
        assertTrue("hasNext should be true at start", it0.hasNext());
        assertEquals("first", it0.next());
        assertFalse("hasNext should be false after consuming element", it0.hasNext());

        // backward iteration
        assertTrue("hasPrevious should be true after next()", it0.hasPrevious());
        assertEquals("first", it0.previous());
        assertFalse("hasPrevious should be false after moving back to start", it0.hasPrevious());

        // move forward again and test set()
        it0.next(); // cursor now at 1
        it0.set("second");
        assertEquals("Element should be updated by set()", "second", elementField.get(list));

        // remove() must throw UnsupportedOperationException
        try {
            it0.remove();
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }

        // add() must also throw UnsupportedOperationException
        try {
            it0.add("x");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }

        // ----- iterator starting at index 1 (valid because element is initialized) -----
        ListIterator<String> it1 = list.listIterator(1);
        assertFalse("hasNext should be false at index 1", it1.hasNext());
        assertTrue("hasPrevious should be true at index 1", it1.hasPrevious());
        assertEquals("second", it1.previous());

        // ----- invalid index should throw IndexOutOfBoundsException -----
        try {
            list.listIterator(2);
            fail("listIterator(2) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {
        }
    }
}
