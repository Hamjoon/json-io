package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_contains_3_SBTest {

    @Test
    public void testContains() {
        // A SingletonList that holds a non‑null element
        SingletonList<String> list = new SingletonList<>("hello");
        // The list should report true for the exact element it holds
        assertTrue("contains should return true for the stored element", list.contains("hello"));
        // It should return false for any other value
        assertFalse("contains should return false for a different element", list.contains("world"));
        // It should also return false when the argument is null (element is non‑null)
        assertFalse("contains should return false when searching for null", list.contains(null));

        // A SingletonList that has not been initialized (empty)
        SingletonList<String> empty = new SingletonList<>();
        // The empty list should never contain any element, even null
        assertFalse("empty list should not contain any element", empty.contains("hello"));
        assertFalse("empty list should not contain null", empty.contains(null));
    }
}
