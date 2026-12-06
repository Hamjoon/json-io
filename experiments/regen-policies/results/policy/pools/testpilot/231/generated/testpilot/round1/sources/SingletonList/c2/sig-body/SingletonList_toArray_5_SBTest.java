package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_toArray_5_SBTest {

    @Test
    public void testToArray() {
        // 1. Verify that a freshly‑created SingletonList (no element set) returns an empty array.
        SingletonList emptyList = new SingletonList();               // element == UNINITIALIZED
        Object[] emptyArray = emptyList.toArray();
        assertEquals("Array should be empty when element is UNINITIALIZED", 0, emptyArray.length);

        // 2. Verify that a SingletonList containing a concrete element returns a single‑element array.
        String expected = "singleton element";
        SingletonList populatedList = new SingletonList(expected);   // element != UNINITIALIZED
        Object[] populatedArray = populatedList.toArray();
        assertEquals("Array should contain exactly one element", 1, populatedArray.length);
        assertEquals("Array element should be the stored singleton value", expected, populatedArray[0]);
    }
}
