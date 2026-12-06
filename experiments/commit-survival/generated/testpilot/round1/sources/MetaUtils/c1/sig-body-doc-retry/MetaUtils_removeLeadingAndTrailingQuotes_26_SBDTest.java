package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_removeLeadingAndTrailingQuotes_26_SBDTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // No surrounding quotes – should be unchanged
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("hello"));

        // Single pair of quotes
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));

        // Two pairs of quotes
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"\"hello\"\""));

        // Three pairs of quotes
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"\"\"hello\"\"\""));

        // Internal escaped quotes must be preserved while outer quotes are stripped
        // The method does not un‑escape the internal \" sequences, so the expected
        // result contains the backslashes.
        assertEquals(
                "this is \\\"really\\\" weird",
                MetaUtils.removeLeadingAndTrailingQuotes("\"\"\"this is \\\"really\\\" weird\"\"\"")
        );

        // Empty string – unchanged
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes(""));

        // Only quotes – all are stripped, resulting in empty string
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\"\"\""));

        // Quotes with surrounding spaces – spaces are retained
        assertEquals(" hello ", MetaUtils.removeLeadingAndTrailingQuotes("\" hello \""));
    }
}
