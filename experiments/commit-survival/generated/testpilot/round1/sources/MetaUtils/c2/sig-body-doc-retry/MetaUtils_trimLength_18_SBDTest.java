package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_trimLength_18_SBDTest {

    @Test
    public void testTrimLength() {
        // Null input should return 0
        assertEquals("Null string should yield length 0", 0, MetaUtils.trimLength(null));

        // Empty string (no characters) should return 0
        assertEquals("Empty string should yield length 0", 0, MetaUtils.trimLength(""));

        // String with only whitespace should be trimmed to empty, length 0
        assertEquals("Whitespace-only string should yield length 0", 0, MetaUtils.trimLength("   \t\n  "));

        // String with leading and trailing whitespace should be trimmed correctly
        assertEquals("String with surrounding spaces", 5, MetaUtils.trimLength("  hello  "));

        // String without any surrounding whitespace should return its full length
        assertEquals("String without surrounding spaces", 11, MetaUtils.trimLength("hello world"));

        // String containing Unicode whitespace characters (e.g., non‑breaking space) is not trimmed by String.trim()
        // Therefore the length includes the NBSP characters.
        assertEquals("String with Unicode whitespace", 6, MetaUtils.trimLength("\u00A0test\u00A0"));
    }
}
