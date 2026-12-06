package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_trimLength_18_SBTest {

    @Test
    public void testTrimLength() {
        // Null input should return 0
        assertEquals(0, MetaUtils.trimLength(null));

        // Empty string should return 0
        assertEquals(0, MetaUtils.trimLength(""));

        // String with only whitespace should return 0 after trim
        assertEquals(0, MetaUtils.trimLength("   \t\n  "));

        // String with leading and trailing whitespace should be trimmed before length is measured
        assertEquals(5, MetaUtils.trimLength("  hello  ")); // "hello".length() == 5

        // String without any surrounding whitespace should return its length unchanged
        assertEquals(4, MetaUtils.trimLength("test"));

        // Mixed whitespace inside the string should be preserved (only outer trim is applied)
        assertEquals(5, MetaUtils.trimLength("  a b c  ")); // trimmed -> "a b c" length 5
    }
}
