package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_add_7_STest {

    @Test
    public void testSingletonListBehavior() {
        // Create a SingletonList with an element via constructor
        SingletonList<String> list = new SingletonList<>("first");

        // Verify initial state
        assertFalse("List should not be empty", list.isEmpty());
        assertEquals("Size should be 1", 1, list.size());
        assertEquals("Element at index 0 should be the one provided", "first", list.get(0));

        // Adding any element must throw UnsupportedOperationException
        try {
            list.add("second");
            fail("add() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Ensure list unchanged after the failed add
        assertEquals("Size should remain 1 after failed add", 1, list.size());
        assertEquals("Element at index 0 should remain unchanged", "first", list.get(0));
    }

    @Test
    public void testEmptySingletonListUnsupportedOperations() {
        // Some implementations allow an empty singleton list via the default constructor
        SingletonList<String> empty = new SingletonList<>();

        // Empty list should be empty
        assertTrue("Empty list should be empty", empty.isEmpty());
        assertEquals("Empty list size should be 0", 0, empty.size());

        // Any mutating operation should throw UnsupportedOperationException
        try {
            empty.add("x");
            fail("add() on empty list should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            empty.set(0, "y");
            fail("set() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }

        try {
            empty.remove(0);
            fail("remove() should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
