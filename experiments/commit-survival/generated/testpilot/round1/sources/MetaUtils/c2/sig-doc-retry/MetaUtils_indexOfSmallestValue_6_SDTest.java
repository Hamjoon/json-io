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

        // Single‑element array should return index 0
        int[] single = {42};
        assertEquals("Single element array should return 0", 0, MetaUtils.indexOfSmallestValue(single));

        // Normal case with distinct values
        int[] distinct = {5, 2, 9, 7, 3};
        assertEquals("Smallest value 2 is at index 1", 1, MetaUtils.indexOfSmallestValue(distinct));

        // Array with duplicate smallest values – last occurrence is returned by the current implementation
        int[] duplicates = {4, 1, 6, 1, 8};
        assertEquals("Last occurrence of smallest value 1 is at index 3", 3, MetaUtils.indexOfSmallestValue(duplicates));

        // Array containing negative numbers – last occurrence of the smallest value is returned
        int[] negatives = {-1, -5, -3, -5, 0};
        assertEquals("Last occurrence of smallest value -5 is at index 3", 3, MetaUtils.indexOfSmallestValue(negatives));
    }
}
