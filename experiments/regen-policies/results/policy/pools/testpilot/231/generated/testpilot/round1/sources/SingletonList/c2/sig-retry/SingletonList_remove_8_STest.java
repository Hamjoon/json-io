package com.cedarsoftware.io.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_remove_8_STest {

    @Test
    public void testRemoveThrowsUnsupportedOperationException() {
        // SingletonList is immutable – any attempt to remove should throw
        SingletonList<String> list = new SingletonList<>("singleton");

        try {
            list.remove("singleton");
            fail("Expected UnsupportedOperationException when removing the existing element");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // list must remain unchanged
        assertEquals("List size should still be 1 after failed removal", 1, list.size());
        assertEquals("The original element should still be present", "singleton", list.get(0));

        // Removing a non‑matching element should also throw
        SingletonList<String> list2 = new SingletonList<>("singleton");

        try {
            list2.remove("different");
            fail("Expected UnsupportedOperationException when removing a non‑matching element");
        } catch (UnsupportedOperationException e) {
            // expected
        }
        // list2 must also remain unchanged
        assertEquals("List size should still be 1 after failed removal", 1, list2.size());
        assertEquals("The original element should still be present", "singleton", list2.get(0));
    }
}
