package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;

import static org.junit.Assert.*;

public class SingletonList_remove_8_STest {

    @Test
    public void testRemove() {
        // --- Scenario 1: remove the sole element ---
        SingletonList<String> list = new SingletonList<>("alpha");
        // remove should return the element that was removed
        assertEquals("remove should return the element when it is present", "alpha", list.remove("alpha"));
        // after removal the list must be empty
        assertEquals("size must be 0 after removal", 0, list.size());
        assertTrue("list should report empty after removal", list.isEmpty());

        // removing again should return null (nothing to remove)
        assertNull("remove should return null when the list is already empty", list.remove("alpha"));

        // --- Scenario 2: attempt to remove a non‑matching element ---
        SingletonList<Integer> intList = new SingletonList<>(123);
        // element not present – remove must return null and list stay unchanged
        assertNull("remove should return null when the element is not present", intList.remove(999));
        assertEquals("size must remain 1 when removal fails", 1, intList.size());
        assertFalse("list should not be empty when removal fails", intList.isEmpty());
    }
}
