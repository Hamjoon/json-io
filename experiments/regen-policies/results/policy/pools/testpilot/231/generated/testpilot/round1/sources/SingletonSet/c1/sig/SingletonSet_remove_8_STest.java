package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_remove_8_STest {

    @Test
    public void testRemove() {
        // Case 1: remove the existing element
        SingletonSet<String> set = new SingletonSet<>("foo");
        assertTrue("remove should return true when element is present", set.remove("foo"));
        assertTrue("set should be empty after successful removal", set.isEmpty());
        assertEquals("size should be 0 after removal", 0, set.size());

        // Case 2: attempt to remove a non‑present element
        SingletonSet<String> set2 = new SingletonSet<>("bar");
        assertFalse("remove should return false when element is absent", set2.remove("baz"));
        assertFalse("set should not be empty when removal fails", set2.isEmpty());
        assertEquals("size should remain 1 when removal fails", 1, set2.size());

        // Case 3: attempt to remove null when the stored element is non‑null
        assertFalse("remove should return false when removing null from non‑null set", set2.remove(null));
        assertEquals("size should still be 1 after attempting to remove null", 1, set2.size());

        // Case 4: remove null when the stored element is null (if supported)
        SingletonSet<Object> nullSet = new SingletonSet<>(null);
        assertTrue("remove should return true when stored element is null and null is removed", nullSet.remove(null));
        assertTrue("set should be empty after removing null element", nullSet.isEmpty());
    }
}
