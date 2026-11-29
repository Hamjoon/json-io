package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_removeLeadingAndTrailingQuotes_26_SDTest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        // No quotes at all – string should be unchanged
        assertEquals("plain", MetaUtils.removeLeadingAndTrailingQuotes("plain"));

        // Single leading and trailing quote – both should be stripped
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));

        // Multiple leading and trailing quotes – all should be stripped
        assertEquals("weird", MetaUtils.removeLeadingAndTrailingQuotes("\"\"\"weird\"\"\""));

        // Mixed quotes with internal quotes – only outermost groups are removed
        assertEquals("this is \"really\" weird", 
                     MetaUtils.removeLeadingAndTrailingQuotes("\"\"\"this is \"really\" weird\"\"\""));

        // Empty string – should stay empty
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes(""));

        // String consisting only of quotes – all quotes removed, resulting in empty string
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\"\"\"\""));

        // Null input – method should return null (defensive programming)
        assertNull(MetaUtils.removeLeadingAndTrailingQuotes(null));
    }
}
