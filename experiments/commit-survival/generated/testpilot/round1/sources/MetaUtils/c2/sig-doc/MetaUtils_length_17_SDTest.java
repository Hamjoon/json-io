package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_length_17_SDTest {

    @Test
    public void testLength() {
        // Null input should return 0, not throw NPE
        assertEquals("Null string should have length 0", 0, MetaUtils.length(null));

        // Empty string should have length 0
        assertEquals("Empty string should have length 0", 0, MetaUtils.length(""));

        // Regular non‑empty strings
        assertEquals("String \"hello\" should have length 5", 5, MetaUtils.length("hello"));
        assertEquals("String \"abc\" should have length 3", 3, MetaUtils.length("abc"));
    }
}
