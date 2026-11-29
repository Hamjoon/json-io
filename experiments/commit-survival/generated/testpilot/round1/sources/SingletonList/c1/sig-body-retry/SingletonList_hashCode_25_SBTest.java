package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;

public class SingletonList_hashCode_25_SBTest {

    @Test
    public void testHashCode() {
        // Case 1: the list is in its uninitialized state – hashCode should be 1
        SingletonList<Object> uninitialized = new SingletonList<>();
        assertEquals("Hash code for uninitialized SingletonList should be 1", 1, uninitialized.hashCode());

        // Case 2: the list contains a non‑null element – hashCode should be based on that element
        SingletonList<String> withElement = new SingletonList<>("foo");
        int expectedWithElement = Arrays.hashCode(new Object[]{"foo"});
        assertEquals("Hash code should match Arrays.hashCode for the stored element", expectedWithElement, withElement.hashCode());

        // Case 3: the list contains a null element – hashCode should be 1 (same as uninitialized)
        SingletonList<Object> withNull = new SingletonList<>(null);
        int expectedWithNull = 1; // SingletonList treats a null element as the uninitialized state for hashCode
        assertEquals("Hash code should handle null element correctly", expectedWithNull, withNull.hashCode());
    }
}
