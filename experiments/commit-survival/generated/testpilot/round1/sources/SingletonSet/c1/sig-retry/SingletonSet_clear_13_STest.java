package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;

import static org.junit.Assert.*;

public class SingletonSet_clear_13_STest {

    @Test
    public void testClearThrowsExceptionOnNonEmptySet() {
        // Create a non‑empty SingletonSet using the element constructor
        SingletonSet<String> set = new SingletonSet<>("alpha");

        // Verify the set is initially populated
        assertEquals("Set should contain one element before clear", 1, set.size());
        assertFalse("Set should report not empty before clear", set.isEmpty());
        assertTrue("Set should contain the inserted element before clear", set.contains("alpha"));
        assertTrue("Iterator should have a next element before clear", set.iterator().hasNext());

        // clear() is not supported – verify that it throws the expected exception
        UnsupportedOperationException thrown = assertThrows(
                UnsupportedOperationException.class,
                set::clear);
        assertEquals("Cannot clear singleton set", thrown.getMessage());

        // After the exception the set must remain unchanged
        assertEquals("Set should still contain one element after failed clear", 1, set.size());
        assertFalse("Set should still report not empty after failed clear", set.isEmpty());
        assertTrue("Set should still contain the element after failed clear", set.contains("alpha"));
    }

    @Test
    public void testClearThrowsExceptionOnEmptySet() {
        // Create an empty SingletonSet
        SingletonSet<String> emptySet = new SingletonSet<>();

        // Verify it is empty
        assertEquals("Empty set should have size 0", 0, emptySet.size());
        assertTrue("Empty set should report empty", emptySet.isEmpty());

        // clear() is not supported – verify that it throws the expected exception
        UnsupportedOperationException thrown = assertThrows(
                UnsupportedOperationException.class,
                emptySet::clear);
        assertEquals("Cannot clear singleton set", thrown.getMessage());

        // The set should still be empty after the exception
        assertEquals("Empty set should remain size 0 after failed clear", 0, emptySet.size());
        assertTrue("Empty set should still report empty after failed clear", emptySet.isEmpty());
    }
}
