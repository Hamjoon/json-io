package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_removeLeadingAndTrailingQuotes_26_SBTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // Strings that are wrapped in matching single or double quotes should have them stripped
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));
        assertEquals("world", MetaUtils.removeLeadingAndTrailingQuotes("'world'"));

        // Mixed quotes: only the outermost matching pair is removed, inner quotes stay intact
        assertEquals("'mixed'", MetaUtils.removeLeadingAndTrailingQuotes("\"'mixed'\""));
        assertEquals("\"mixed\"", MetaUtils.removeLeadingAndTrailingQuotes("'\"mixed\"'"));

        // Strings without surrounding quotes are returned unchanged
        assertEquals("noquotes", MetaUtils.removeLeadingAndTrailingQuotes("noquotes"));
        assertEquals("a\"b'c", MetaUtils.removeLeadingAndTrailingQuotes("a\"b'c"));

        // Edge cases: empty string, a single quote character, and an empty quoted string
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes(""));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("''"));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\""));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("'"));
    }
}
