package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_indexOfSmallestValue_6_SDTest {

    @Test
    public void testIndexOfSmallestValue() {
        // Empty array should return -1
        int[] empty = new int[0];
        assertEquals("Empty array should return -1", -1, MetaUtils.indexOfSmallestValue(empty));

        // Single element array should return index 0
        int[] single = {42};
        assertEquals("Single element array should return 0", 0, MetaUtils.indexOfSmallestValue(single));

        // Normal case with distinct values
        int[] distinct = {5, 2, 9, 3, 7};
        assertEquals("Smallest value 2 is at index 1", 1, MetaUtils.indexOfSmallestValue(distinct));

        // Array with duplicate smallest values – should return the first occurrence
        int[] duplicates = {5, 2, 9, 2, 3};
        assertEquals("First occurrence of smallest value 2 is at index 1", 1, MetaUtils.indexOfSmallestValue(duplicates));

        // Array with negative numbers – the method returns the index of the smallest absolute value
        int[] negatives = {-1, -5, 0, -5, 2};
        assertEquals("Smallest absolute value 0 is at index 2", 2, MetaUtils.indexOfSmallestValue(negatives));
    }
}
