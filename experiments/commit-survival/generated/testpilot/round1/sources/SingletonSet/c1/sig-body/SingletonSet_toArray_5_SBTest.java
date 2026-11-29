package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SingletonSet_toArray_5_SBTest {

    @Test
    public void testToArray() {
        // 1. Verify that a newly‑created SingletonSet reports an empty array
        SingletonSet<String> set = new SingletonSet<>();
        Object[] emptyArray = set.toArray();
        assertEquals("Empty set should produce an array of length 0", 0, emptyArray.length);

        // 2. Add a single element and verify that toArray returns an array containing that element
        set.add("testValue");
        Object[] singleArray = set.toArray();
        assertEquals("Set with one element should produce an array of length 1", 1, singleArray.length);
        assertEquals("Array element should be the value added to the set", "testValue", singleArray[0]);

        // 3. Ensure that each call returns a new array instance (no shared mutable state)
        Object[] anotherArray = set.toArray();
        assertNotSame("Each call to toArray should return a new array instance", singleArray, anotherArray);
        assertArrayEquals("Content of subsequent toArray calls must be identical", new Object[]{"testValue"}, anotherArray);
    }
}
