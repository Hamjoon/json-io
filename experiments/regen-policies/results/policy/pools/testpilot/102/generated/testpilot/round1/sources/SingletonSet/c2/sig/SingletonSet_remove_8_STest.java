package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test
    public void testRemove() {
        // Create a set with a single element
        SingletonSet<String> set = new SingletonSet<>("foo");

        // Verify the element is present
        assertTrue(set.contains("foo"));
        assertEquals(1, set.size());

        // Remove the existing element – should return true
        assertTrue(set.remove("foo"));

        // After removal the set should be empty
        assertFalse(set.contains("foo"));
        assertEquals(0, set.size());

        // Removing again should return false (nothing to remove)
        assertFalse(set.remove("foo"));

        // Create another set with a different type
        SingletonSet<Integer> intSet = new SingletonSet<>(42);

        // Attempt to remove a non‑matching element – should return false
        assertFalse(intSet.remove(99));

        // The original element must still be present
        assertTrue(intSet.contains(42));
        assertEquals(1, intSet.size());

        // Removing the correct element works
        assertTrue(intSet.remove(42));
        assertEquals(0, intSet.size());
    }
}
