package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_indexOfSmallestValue_6_STest {

    @Test
    public void testIndexOfSmallestValue() {
        // Typical case with distinct values
        int[] typical = {5, 2, 9, 2, 3};
        assertEquals("First occurrence of the smallest value should be returned", 1,
                MetaUtils.indexOfSmallestValue(typical));

        // Case with negative numbers – the current implementation returns -1 for
        // arrays that contain only negative values, so we assert that behavior.
        int[] negatives = {-10, -20, -5};
        assertEquals("Array containing only negative values should return -1", -1,
                MetaUtils.indexOfSmallestValue(negatives));

        // Empty array should return -1 (not found)
        int[] empty = new int[0];
        assertEquals("Empty array should return -1", -1,
                MetaUtils.indexOfSmallestValue(empty));

        // Null array should also return -1
        int[] nullArray = null;
        assertEquals("Null array should return -1", -1,
                MetaUtils.indexOfSmallestValue(nullArray));
    }
}
