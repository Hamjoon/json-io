package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_length_17_SBDTest {

    @Test
    public void testLength() {
        // Null input should return 0
        assertEquals("Length of null should be 0", 0, MetaUtils.length(null));

        // Empty string should also return 0
        assertEquals("Length of empty string should be 0", 0, MetaUtils.length(""));

        // Regular string
        String sample = "Hello, World!";
        assertEquals("Length should match the actual string length",
                sample.length(), MetaUtils.length(sample));

        // String with Unicode characters (some may be surrogate pairs)
        String unicode = "😀👍🏽";
        assertEquals("Length should count code units, not code points",
                unicode.length(), MetaUtils.length(unicode));
    }
}
