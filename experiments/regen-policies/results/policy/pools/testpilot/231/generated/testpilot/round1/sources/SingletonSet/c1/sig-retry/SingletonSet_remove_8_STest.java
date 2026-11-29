package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveExistingElement() {
        SingletonSet<String> set = new SingletonSet<>("foo");
        // The SingletonSet does not support removal, so an exception is expected.
        set.remove("foo");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveNonExistingElement() {
        SingletonSet<String> set = new SingletonSet<>("bar");
        // Attempting to remove an element that is not present should still throw.
        set.remove("baz");
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveNullFromNonNullSet() {
        SingletonSet<String> set = new SingletonSet<>("bar");
        // Removing null from a set that holds a non‑null value is unsupported.
        set.remove(null);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testRemoveNullFromNullSet() {
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        // Even when the stored element is null, removal is not supported.
        nullSet.remove(null);
    }

    @Test
    public void testSetStateUnchangedAfterFailedRemoveAttempt() {
        // Verify that the set remains unchanged after a remove attempt that throws.
        SingletonSet<String> set = new SingletonSet<>("foo");
        try {
            set.remove("bar");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
        assertFalse("set should still contain its element", set.isEmpty());
        assertEquals("size should still be 1", 1, set.size());
        assertTrue("set should still contain the original element", set.contains("foo"));
    }
}
