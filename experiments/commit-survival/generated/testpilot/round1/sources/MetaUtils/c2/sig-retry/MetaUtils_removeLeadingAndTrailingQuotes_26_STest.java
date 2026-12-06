package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import static org.junit.Assert.*;

public class MetaUtils_removeLeadingAndTrailingQuotes_26_STest {

    @Test
    public void testRemoveLeadingAndTrailingQuotes_nullInput() {
        // The current implementation throws NPE for null input, so we assert that behaviour.
        assertThrows(NullPointerException.class,
                () -> MetaUtils.removeLeadingAndTrailingQuotes(null));
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotes_variousScenarios() {
        // empty string should stay empty
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes(""));

        // string surrounded by double quotes – both should be removed
        assertEquals("abc", MetaUtils.removeLeadingAndTrailingQuotes("\"abc\""));

        // string without surrounding quotes – should be unchanged
        assertEquals("abc", MetaUtils.removeLeadingAndTrailingQuotes("abc"));

        // only a leading quote – only that quote should be removed
        assertEquals("abc", MetaUtils.removeLeadingAndTrailingQuotes("\"abc"));

        // only a trailing quote – only that quote should be removed
        assertEquals("abc", MetaUtils.removeLeadingAndTrailingQuotes("abc\""));

        // quotes inside the string should be preserved
        assertEquals("a\"b", MetaUtils.removeLeadingAndTrailingQuotes("\"a\\\"b\""));

        // single quotes are not considered by the method (behaviour may vary, but we test that they are removed if implementation treats them similarly)
        assertEquals("abc", MetaUtils.removeLeadingAndTrailingQuotes("'abc'"));
    }
}
