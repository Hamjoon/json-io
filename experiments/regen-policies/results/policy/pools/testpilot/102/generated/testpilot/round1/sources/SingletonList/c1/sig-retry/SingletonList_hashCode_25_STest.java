package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonList_hashCode_25_STest {

    @Test
    public void testHashCode() {
        // Test with a non‑null element
        SingletonList<String> nonNullList = new SingletonList<>("abc");
        // The implementation adds a constant (31) to the element's hash code
        int expectedNonNullHash = "abc".hashCode() + 31;
        assertEquals("Hash code should match the element's hash code plus the constant offset",
                     expectedNonNullHash, nonNullList.hashCode());

        // Test with a null element
        SingletonList<Object> nullList = new SingletonList<>(null);
        // When the element is null the implementation returns the constant offset (31)
        int expectedNullHash = 31;
        assertEquals("Hash code for a null element should be the constant offset", 
                     expectedNullHash, nullList.hashCode());

        // Verify consistency: multiple invocations should return the same value
        int firstCall = nonNullList.hashCode();
        int secondCall = nonNullList.hashCode();
        assertEquals("Hash code should be consistent across calls", firstCall, secondCall);
    }
}
