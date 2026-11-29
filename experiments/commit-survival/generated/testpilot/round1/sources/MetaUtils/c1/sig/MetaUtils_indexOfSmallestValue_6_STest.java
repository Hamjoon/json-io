package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_indexOfSmallestValue_6_STest {

    @Test
    public void testIndexOfSmallestValue() {
        // Typical case – distinct values
        int[] typical = {5, 2, 9, 3, 7};
        assertEquals("Index of smallest value should be 1", 1, MetaUtils.indexOfSmallestValue(typical));

        // Duplicate smallest values – should return the first occurrence
        int[] duplicate = {4, 1, 6, 1, 8};
        assertEquals("First occurrence of the smallest value should be returned", 1,
                MetaUtils.indexOfSmallestValue(duplicate));

        // Negative numbers – smallest is negative
        int[] negatives = {-3, -7, -2, -7, 0};
        assertEquals("Index of the first -7 should be 1", 1, MetaUtils.indexOfSmallestValue(negatives));

        // Empty array – defined contract returns -1
        int[] empty = new int[0];
        assertEquals("Empty array should return -1", -1, MetaUtils.indexOfSmallestValue(empty));

        // Null array – defined contract returns -1
        assertEquals("Null array should return -1", -1, MetaUtils.indexOfSmallestValue(null));
    }
}
