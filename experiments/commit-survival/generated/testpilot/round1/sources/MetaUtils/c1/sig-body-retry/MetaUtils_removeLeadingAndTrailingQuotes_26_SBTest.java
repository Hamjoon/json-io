package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_removeLeadingAndTrailingQuotes_26_SBTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // Strings that are wrapped in matching double quotes should have them stripped
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));
        // Single quotes are not stripped by the current implementation
        assertEquals("'world'", MetaUtils.removeLeadingAndTrailingQuotes("'world'"));

        // Mixed quotes: only the outermost matching pair is removed, inner quotes stay intact
        assertEquals("'mixed'", MetaUtils.removeLeadingAndTrailingQuotes("\"'mixed'\""));
        // Outer single quotes are not stripped, inner double quotes remain
        assertEquals("'\"mixed\"'", MetaUtils.removeLeadingAndTrailingQuotes("'\"mixed\"'"));

        // Strings without surrounding quotes are returned unchanged
        assertEquals("noquotes", MetaUtils.removeLeadingAndTrailingQuotes("noquotes"));
        assertEquals("a\"b'c", MetaUtils.removeLeadingAndTrailingQuotes("a\"b'c"));

        // Edge cases: empty string, an empty quoted string, and lone quote characters
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes(""));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\""));
        // Empty single‑quoted string is not stripped, so it remains as two single quotes
        assertEquals("''", MetaUtils.removeLeadingAndTrailingQuotes("''"));
        // Lone double quote is stripped, resulting in an empty string
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\""));
        // Lone single quote is not stripped, so it remains
        assertEquals("'", MetaUtils.removeLeadingAndTrailingQuotes("'"));
    }
}
