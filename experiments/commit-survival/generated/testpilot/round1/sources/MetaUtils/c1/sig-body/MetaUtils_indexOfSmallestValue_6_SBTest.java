package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class MetaUtils_indexOfSmallestValue_6_SBTest {

    @Test
    public void testIndexOfSmallestValue() {
        // Null array should return -1
        assertEquals(-1, MetaUtils.indexOfSmallestValue(null));

        // Empty array should return -1
        assertEquals(-1, MetaUtils.indexOfSmallestValue(new int[0]));

        // All negative values – method ignores negatives, returns -1
        assertEquals(-1, MetaUtils.indexOfSmallestValue(new int[]{-5, -1, -10}));

        // Single non‑negative element – index 0
        assertEquals(0, MetaUtils.indexOfSmallestValue(new int[]{42}));

        // Typical case with distinct non‑negative values
        int[] distinct = {5, 3, 9, 1, 7};
        assertEquals(3, MetaUtils.indexOfSmallestValue(distinct));

        // Duplicate smallest values – first occurrence should be returned
        int[] duplicates = {4, 2, 2, 8};
        assertEquals(1, MetaUtils.indexOfSmallestValue(duplicates));

        // Mix of negative and non‑negative values – negatives are ignored
        int[] mixed = {-3, 0, 5, -1, 2};
        assertEquals(1, MetaUtils.indexOfSmallestValue(mixed));
    }
}
