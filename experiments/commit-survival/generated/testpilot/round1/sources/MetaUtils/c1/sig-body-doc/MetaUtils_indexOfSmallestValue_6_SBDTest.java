package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_indexOfSmallestValue_6_SBDTest {

    @Test
    public void testIndexOfSmallestValue() {
        // Typical case: mixed positive numbers
        int[] mixed = {5, 2, 9, 1, 3};
        assertEquals("Index of smallest positive value should be 3", 3, MetaUtils.indexOfSmallestValue(mixed));

        // Case with negative numbers: negatives are ignored, zero is the smallest acceptable value
        int[] withNegatives = {-5, -2, 0, 4};
        assertEquals("Index should point to zero (value 0) at position 2", 2, MetaUtils.indexOfSmallestValue(withNegatives));

        // All values are negative: no value > -1, should return -1
        int[] allNegatives = {-3, -1, -7};
        assertEquals("All values are negative, should return -1", -1, MetaUtils.indexOfSmallestValue(allNegatives));

        // Empty array: should return -1
        int[] empty = {};
        assertEquals("Empty array should return -1", -1, MetaUtils.indexOfSmallestValue(empty));

        // Null array: should return -1
        assertEquals("Null array should return -1", -1, MetaUtils.indexOfSmallestValue(null));
    }
}
