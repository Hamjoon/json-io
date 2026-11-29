package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_indexOfSmallestValue_6_SBDTest {

    @Test
    public void testIndexOfSmallestValue() {
        // Null array should return -1
        assertEquals(-1, MetaUtils.indexOfSmallestValue(null));

        // Empty array should return -1
        assertEquals(-1, MetaUtils.indexOfSmallestValue(new int[0]));

        // Normal case: smallest positive value
        assertEquals(3, MetaUtils.indexOfSmallestValue(new int[]{5, 3, 9, 1, 2}));

        // All zeros – first occurrence should be returned
        assertEquals(0, MetaUtils.indexOfSmallestValue(new int[]{0, 0, 0}));

        // All negative values – should be ignored, result -1
        assertEquals(-1, MetaUtils.indexOfSmallestValue(new int[]{-5, -2, -10}));

        // Mixed negatives and positives – negatives ignored
        assertEquals(2, MetaUtils.indexOfSmallestValue(new int[]{7, -1, 3, -2, 5}));

        // Duplicate smallest values – first index returned
        assertEquals(1, MetaUtils.indexOfSmallestValue(new int[]{Integer.MAX_VALUE, 100, 100}));
    }
}
