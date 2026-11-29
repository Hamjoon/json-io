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

        // 1) Array with exact size (1). The method should fill the array and return the same instance.
        String[] exactSize = new String[1];
        String[] resultExact = set.toArray(exactSize);
        assertSame("When the supplied array has exact size, the same array should be returned", exactSize, resultExact);
        assertArrayEquals(new String[]{"hello"}, resultExact);

        // 2) Array larger than needed (size 2). The method should fill the first slot,
        // set the element after the last to null, and return the same array.
        String[] larger = new String[2];
        String[] resultLarger = set.toArray(larger);
        assertSame("When the supplied array is larger, the same array should be returned", larger, resultLarger);
        assertArrayEquals(new String[]{"hello", null}, resultLarger);

        // 3) Array smaller than needed (size 0). The method should allocate a new array of the
        // correct runtime type and size, leaving the original array untouched.
        String[] smaller = new String[0];
        String[] resultSmaller = set.toArray(smaller);
        assertNotSame("When the supplied array is too small, a new array must be created", smaller, resultSmaller);
        assertThat("The new array must be of the same component type as the supplied array",
                resultSmaller.getClass(), equalTo(String[].class));
        assertArrayEquals(new String[]{"hello"}, resultSmaller);
    }
}
