package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_length_17_SBTest {

    @Test
    public void testLength() {
        // Null input should return 0
        assertEquals(0, MetaUtils.length(null));

        // Empty string should return 0
        assertEquals(0, MetaUtils.length(""));

        // Typical non‑empty strings
        assertEquals(5, MetaUtils.length("hello"));
        assertEquals(3, MetaUtils.length("abc"));
        assertEquals(10, MetaUtils.length("0123456789"));
    }
}
