package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_removeLeadingAndTrailingQuotes_26_SDTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // No quotes at all – string should be unchanged
        assertEquals("no quotes", MetaUtils.removeLeadingAndTrailingQuotes("no quotes"));

        // Single leading and trailing double‑quote
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));

        // Multiple leading and trailing double‑quotes
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"\"hello\"\""));
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"\"\"hello\"\"\""));

        // Embedded quotes should be preserved
        String withEmbedded = "\"this is \"really\" weird\"";
        assertEquals("this is \"really\" weird", MetaUtils.removeLeadingAndTrailingQuotes(withEmbedded));

        // Multiple leading/trailing quotes with embedded quotes
        String complex = "\"\"\"this is \"really\" weird\"\"\"";
        assertEquals("this is \"really\" weird", MetaUtils.removeLeadingAndTrailingQuotes(complex));

        // Empty string – remains empty
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes(""));

        // String consisting only of quotes – all are stripped, yielding empty string
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\"\""));

        // Null input – method should safely return null (no NPE)
        assertNull(MetaUtils.removeLeadingAndTrailingQuotes(null));
    }
}
