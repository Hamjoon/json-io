package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test
    public void testRemoveUnsupported() {
        // Create a set with a single element
        SingletonSet<String> set = new SingletonSet<>("foo");

        // Verify the element is present
        assertTrue(set.contains("foo"));
        assertEquals(1, set.size());

        // Removal is not supported – expect an exception
        assertThrows(UnsupportedOperationException.class, () -> set.remove("foo"));

        // The set should remain unchanged
        assertTrue(set.contains("foo"));
        assertEquals(1, set.size());

        // Create another set with a different type
        SingletonSet<Integer> intSet = new SingletonSet<>(42);

        // Attempt to remove a non‑matching element – also unsupported
        assertThrows(UnsupportedOperationException.class, () -> intSet.remove(99));

        // The original element must still be present
        assertTrue(intSet.contains(42));
        assertEquals(1, intSet.size());

        // Removing the correct element is also unsupported
        assertThrows(UnsupportedOperationException.class, () -> intSet.remove(42));

        // The set should still contain the original element
        assertTrue(intSet.contains(42));
        assertEquals(1, intSet.size());
    }
}
