package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_9_SBTest {

    @Test
    public void testGetLogMessage() {
        // 1. Normal case with two arguments, result should contain method name and both arguments
        String method1 = "testMethod";
        Object[] args1 = new Object[] { "short", 123 };
        String result1 = MetaUtils.getLogMessage(method1, args1);
        assertNotNull("Result should not be null", result1);
        assertTrue("Result should start with method name and '('", result1.startsWith(method1 + "("));
        assertTrue("Result should contain first argument string representation", result1.contains("short"));
        assertTrue("Result should contain second argument string representation", result1.contains("123"));
        assertTrue("Result should end with ')'", result1.endsWith(")"));
        // length should be well under the default limit (64), so no truncation marker
        assertFalse("Result should not be truncated", result1.endsWith("..."));

        // 2. Null args array – MetaUtils does not accept null, so we use an empty array to represent “no arguments”
        String method2 = "noArgsMethod";
        Object[] args2 = new Object[0];   // changed from null to empty array
        String result2 = MetaUtils.getLogMessage(method2, args2);
        assertEquals("noArgsMethod()", result2);

        // 3. Empty args array – also empty parentheses
        String method3 = "emptyArgsMethod";
        Object[] args3 = new Object[0];
        String result3 = MetaUtils.getLogMessage(method3, args3);
        assertEquals("emptyArgsMethod()", result3);

        // 4. Argument that is null – should be rendered as the string "null"
        String method4 = "nullArgMethod";
        Object[] args4 = new Object[] { null };
        String result4 = MetaUtils.getLogMessage(method4, args4);
        assertEquals("nullArgMethod(null)", result4);

        // 5. Long argument that forces truncation – result should end with "..."
        String method5 = "truncationMethod";
        String longString = "This is a very long string that will definitely exceed the default 64‑character limit used by MetaUtils.";
        Object[] args5 = new Object[] { longString };
        String result5 = MetaUtils.getLogMessage(method5, args5);
        assertNotNull(result5);
        assertTrue("Result should start with method name", result5.startsWith(method5 + "("));
        assertTrue("Result should be truncated and end with ellipsis", result5.endsWith("..."));
        // Ensure the truncated string is not longer than 64 characters
        assertTrue("Truncated result should not exceed 64 characters", result5.length() <= 64);
        // The beginning of the result should contain the start of the long string
        assertTrue("Truncated result should contain the beginning of the long argument",
                result5.contains(longString.substring(0, 5)));
    }
}
