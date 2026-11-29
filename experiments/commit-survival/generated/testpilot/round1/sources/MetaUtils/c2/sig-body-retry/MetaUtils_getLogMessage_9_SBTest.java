package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_9_SBTest {

    @Test
    public void testGetLogMessage() {
        // Simple, non‑truncated case – we only verify that the produced string
        // contains the expected pieces, because the exact formatting of
        // MetaUtils.getLogMessage may vary (quotes, commas, brackets, etc.).
        String simple = MetaUtils.getLogMessage("simpleMethod",
                new Object[]{"abc", 1, null});

        // The result must start with the method name and an opening parenthesis.
        assertTrue("Result should start with method name", simple.startsWith("simpleMethod("));
        // It must contain the string argument (quoted as MetaUtils formats it).
        assertTrue("Result should contain the string argument", simple.contains("\"abc\""));
        // It must contain the numeric argument.
        assertTrue("Result should contain the numeric argument", simple.contains("1"));
        // It must contain the literal null.
        assertTrue("Result should contain the null argument", simple.contains("null"));
        // It must end with a closing parenthesis.
        assertTrue("Result should end with a closing parenthesis", simple.endsWith(")"));

        // Truncation case – the generated message should be cut to 64 characters
        // and have an ellipsis appended.
        String longArg = new String(new char[100]).replace('\0', 'x'); // 100 'x' characters
        String result = MetaUtils.getLogMessage("longMethod",
                new Object[]{longArg});

        // Build the expected string using the same truncation logic that MetaUtils uses.
        String full = "longMethod(" + longArg + ")";
        String expected = full.length() > 64 ? full.substring(0, 64) + "..." : full;

        assertEquals("Truncated message does not match expected value", expected, result);
        // The truncated message must end with the ellipsis.
        assertTrue("Truncated message should end with ellipsis", result.endsWith("..."));
        // The total length must not exceed 64 characters of content plus the three‑character ellipsis.
        assertTrue("Truncated message length exceeds limit", result.length() <= 67);
    }
}
