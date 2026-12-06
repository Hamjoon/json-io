package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_length_17_STest {

    @Test
    public void testLength() {
        // Null input should be treated as length 0
        assertEquals("Length of null should be 0", 0, MetaUtils.length(null));

        // Empty string should have length 0
        assertEquals("Length of empty string should be 0", 0, MetaUtils.length(""));

        // Regular non‑empty string
        assertEquals("Length of \"abc\" should be 3", 3, MetaUtils.length("abc"));

        // String with Unicode characters (each counts as one code unit)
        assertEquals("Length of \"😀👍\" should be 2", 2, MetaUtils.length("😀👍"));
    }
}
