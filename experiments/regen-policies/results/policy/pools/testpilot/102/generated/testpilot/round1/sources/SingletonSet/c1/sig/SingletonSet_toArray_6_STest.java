package com.cedarsoftware.io.util;

import com.cedarsoftware.io.util.SingletonSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SingletonSet_toArray_6_STest {

    @Test
    public void testToArray() {
        // Create a SingletonSet containing a single String element.
        SingletonSet<String> set = new SingletonSet<>("hello");

        // 1) Provide an array of exact size 1 – the same array should be returned,
        //    and it should contain the element.
        String[] exactSize = new String[1];
        String[] resultExact = set.toArray(exactSize);
        assertSame("Array of exact size should be returned unchanged", exactSize, resultExact);
        assertEquals("hello", resultExact[0]);

        // 2) Provide an array that is too small (size 0) – a new array must be created.
        String[] tooSmall = new String[0];
        String[] resultNew = set.toArray(tooSmall);
        assertNotSame("Array too small should cause a new array to be allocated", tooSmall, resultNew);
        assertEquals("Resulting array should have length 1", 1, resultNew.length);
        assertEquals("hello", resultNew[0]);

        // 3) Provide an array larger than needed – the same array should be returned,
        //    the element placed at index 0 and the element at index 1 set to null.
        String[] larger = new String[2];
        larger[0] = "initial";
        larger[1] = "initial2";
        String[] resultLarger = set.toArray(larger);
        assertSame("Larger array should be returned unchanged", larger, resultLarger);
        assertEquals("hello", resultLarger[0]);
        assertNull("Element after the singleton should be null", resultLarger[1]);
    }
}
