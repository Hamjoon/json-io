package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_size_1_SBTest {

    @Test
    public void testSize() {
        // A newly created SingletonList has no element (UNINITIALIZED) and should report size 0
        SingletonList emptyList = new SingletonList();
        assertEquals("Size should be 0 when the list is uninitialized", 0, emptyList.size());

        // When constructed with a non‑null element, size() must return 1
        SingletonList populatedList = new SingletonList("test-element");
        assertEquals("Size should be 1 when the list contains an element", 1, populatedList.size());
    }
}
