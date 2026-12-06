package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_6_STest {

    @Test
    public void testToArray() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("hello");

        // -------------------------------------------------
        // 1. Zero‑length array – a new array must be allocated.
        // -------------------------------------------------
        String[] zero = new String[0];
        String[] resultZero = set.toArray(zero);
        assertNotSame("A new array should be created when the supplied array is too small", zero, resultZero);
        assertArrayEquals("The returned array must contain the singleton element", new String[]{"hello"}, resultZero);

        // -------------------------------------------------
        // 2. Exact‑size array – the supplied array should be used.
        // -------------------------------------------------
        String[] exact = new String[1];
        String[] resultExact = set.toArray(exact);
        assertSame("When the supplied array is exactly the right size, it should be returned", exact, resultExact);
        assertArrayEquals("The supplied array must now contain the singleton element", new String[]{"hello"}, resultExact);

        // -------------------------------------------------
        // 3. Larger array – element placed at index 0 and a null terminator at index 1.
        // -------------------------------------------------
        String[] larger = new String[3];
        larger[0] = "x";
        larger[1] = "y";
        larger[2] = "z";
        String[] resultLarger = set.toArray(larger);
        assertSame("When the supplied array is larger than needed, it should be returned", larger, resultLarger);
        assertEquals("First position must hold the singleton element", "hello", resultLarger[0]);
        assertNull("The element immediately after the last populated slot must be set to null", resultLarger[1]);
        // The remaining slots are left untouched by the contract; no assertion needed.

        // -------------------------------------------------
        // 4. Null array – must throw NullPointerException as per Collection contract.
        // -------------------------------------------------
        try {
            set.toArray((String[]) null);
            fail("Expected NullPointerException when passing a null array");
        } catch (NullPointerException expected) {
            // Expected exception – test passes.
        }
    }
}
