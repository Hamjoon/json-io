package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_hashCode_25_STest {

    @Test
    public void testHashCode() {
        // Test with a non‑null element
        SingletonList<String> nonNullList = new SingletonList<>("abc");
        int expectedNonNullHash = "abc".hashCode();
        assertEquals("Hash code should match the element's hash code", expectedNonNullHash, nonNullList.hashCode());

        // Test with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        assertEquals("Hash code for a null element should be 0", 0, nullList.hashCode());

        // Verify consistency: multiple invocations should return the same value
        int firstCall = nonNullList.hashCode();
        int secondCall = nonNullList.hashCode();
        assertEquals("Hash code should be consistent across calls", firstCall, secondCall);
    }
}
