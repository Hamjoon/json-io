package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_trimLength_18_SBDTest {

    @Test
    public void testTrimLength() {
        // Null input should return 0
        assertEquals(0, MetaUtils.trimLength(null));

        // Empty string (no characters) should return 0 after trim
        assertEquals(0, MetaUtils.trimLength(""));

        // String with only whitespace should be trimmed to empty, length 0
        assertEquals(0, MetaUtils.trimLength("   \t\n  "));

        // String with leading and trailing whitespace should be trimmed correctly
        assertEquals(5, MetaUtils.trimLength("  hello  ")); // "hello".length() == 5

        // String without any surrounding whitespace should return its original length
        assertEquals(4, MetaUtils.trimLength("test"));

        // String with internal whitespace should keep internal spaces after trim
        assertEquals(7, MetaUtils.trimLength("  a b c  ")); // "a b c".length() == 7

        // Unicode characters are counted correctly after trim
        assertEquals(3, MetaUtils.trimLength("  \u2603\u2603\u2603  ")); // three snowmen
    }
}
