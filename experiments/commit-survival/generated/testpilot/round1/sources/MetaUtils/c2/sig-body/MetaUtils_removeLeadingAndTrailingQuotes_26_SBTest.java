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

        // Only leading quote: should be removed only if the pattern matches both sides,
        // otherwise the method will leave it unchanged. The expected behaviour of the
        // current implementation is to leave it unchanged because the regex looks for
        // a pair of quotes.
        assertEquals("\"partial", MetaUtils.removeLeadingAndTrailingQuotes("\"partial"));

        // Only trailing quote: same reasoning as above
        assertEquals("partial\"", MetaUtils.removeLeadingAndTrailingQuotes("partial\""));

        // Empty string surrounded by quotes should become an empty string
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\""));

        // Quotes inside the string should be preserved
        assertEquals("he\"llo", MetaUtils.removeLeadingAndTrailingQuotes("\"he\\\"llo\""));
    }
}
