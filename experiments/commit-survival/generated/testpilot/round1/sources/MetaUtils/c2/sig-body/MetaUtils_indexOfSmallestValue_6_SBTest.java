package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_indexOfSmallestValue_6_SBTest {

    @Test
    public void testIndexOfSmallestValue() {
        // Null array should return -1
        assertEquals(-1, MetaUtils.indexOfSmallestValue(null));

        // Empty array should return -1
        assertEquals(-1, MetaUtils.indexOfSmallestValue(new int[] {}));

        // All negative values – no non‑negative element, should return -1
        assertEquals(-1, MetaUtils.indexOfSmallestValue(new int[] { -5, -2, -10 }));

        // Normal case – smallest positive value
        int[] normal = {5, 3, 9, 1, 4};
        assertEquals(3, MetaUtils.indexOfSmallestValue(normal));

        // Zero is the smallest non‑negative value; first occurrence should be returned
        int[] withZero = {2, 0, 5, 0, 3};
        assertEquals(1, MetaUtils.indexOfSmallestValue(withZero));

        // Duplicate smallest positive values – first index should be returned
        int[] duplicateMin = {7, 2, 2, 5};
        assertEquals(1, MetaUtils.indexOfSmallestValue(duplicateMin));
    }
}
