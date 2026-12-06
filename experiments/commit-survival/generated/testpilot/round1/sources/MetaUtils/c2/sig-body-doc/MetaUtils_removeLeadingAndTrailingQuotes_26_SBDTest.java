package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_removeLeadingAndTrailingQuotes_26_SBDTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // No quotes
        assertEquals("plain", MetaUtils.removeLeadingAndTrailingQuotes("plain"));

        // Single pair of quotes
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));

        // Multiple leading and trailing quotes
        assertEquals("world", MetaUtils.removeLeadingAndTrailingQuotes("\"\"world\"\""));
        assertEquals("test", MetaUtils.removeLeadingAndTrailingQuotes("\"\"\"test\"\"\""));

        // Internal quotes must be preserved
        assertEquals("a\"b\"c", MetaUtils.removeLeadingAndTrailingQuotes("\"a\"b\"c\""));
        assertEquals("x\"y\"z", MetaUtils.removeLeadingAndTrailingQuotes("\"\"x\"y\"z\"\""));

        // Empty string and only quotes
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes(""));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\"\"\""));
    }
}
