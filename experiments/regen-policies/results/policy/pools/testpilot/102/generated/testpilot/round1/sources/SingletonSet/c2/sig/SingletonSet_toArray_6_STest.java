package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_6_STest {

    @Test
    public void testToArray() {
        // Create a SingletonSet containing a single element.
        SingletonSet<String> set = new SingletonSet<>("hello");

        // 1. Pass an array of length 0 – a new array should be allocated.
        String[] zeroLength = new String[0];
        String[] resultZero = set.toArray(zeroLength);
        assertNotSame("A new array must be created when the supplied array is too small", zeroLength, resultZero);
        assertArrayEquals("The returned array must contain the singleton element", new String[]{"hello"}, resultZero);

        // 2. Pass an array of exact size – the same array should be returned, populated with the element.
        String[] exactSize = new String[1];
        String[] resultExact = set.toArray(exactSize);
        assertSame("When the supplied array is exactly the right size, it must be returned", exactSize, resultExact);
        assertEquals("hello", resultExact[0]);

        // 3. Pass an array larger than needed – the same array should be returned,
        //    the first slot filled, and the element after the last filled slot set to null.
        String[] larger = new String[2];
        larger[0] = "old0";
        larger[1] = "old1";
        String[] resultLarger = set.toArray(larger);
        assertSame("When the supplied array is larger, it must be returned unchanged", larger, resultLarger);
        assertEquals("hello", resultLarger[0]);
        assertNull("The element after the last populated slot must be set to null", resultLarger[1]);

        // 4. Passing a null array must throw NullPointerException (as per Collection contract).
        try {
            set.toArray((String[]) null);
            fail("Expected NullPointerException when passing null to toArray(T[])");
        } catch (NullPointerException expected) {
            // Expected exception.
        }
    }
}
