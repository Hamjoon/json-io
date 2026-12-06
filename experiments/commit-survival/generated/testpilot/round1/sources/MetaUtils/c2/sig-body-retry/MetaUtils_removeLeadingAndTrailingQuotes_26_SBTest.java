package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_removeLeadingAndTrailingQuotes_26_SBTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // Simple case: both leading and trailing quotes are removed
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));

        // No surrounding quotes: string should be returned unchanged
        assertEquals("world", MetaUtils.removeLeadingAndTrailingQuotes("world"));

        // Only leading quote: the current implementation removes the leading quote
        // even when a matching trailing quote is absent.
        assertEquals("partial", MetaUtils.removeLeadingAndTrailingQuotes("\"partial"));

        // Only trailing quote: the current implementation removes the trailing quote
        // even when a matching leading quote is absent.
        assertEquals("partial", MetaUtils.removeLeadingAndTrailingQuotes("partial\""));

        // Empty string surrounded by quotes should become an empty string
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\""));

        // Quotes inside the string should be preserved (outer quotes are stripped)
        assertEquals("he\"llo", MetaUtils.removeLeadingAndTrailingQuotes("\"he\\\"llo\""));
    }
}
