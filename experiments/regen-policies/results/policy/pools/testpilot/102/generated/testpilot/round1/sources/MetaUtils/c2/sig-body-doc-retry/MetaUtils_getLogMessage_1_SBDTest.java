package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SBDTest {

    @Test
    public void testGetLogMessage() {
        // 1. Normal case with a short argument and a long argument that must be truncated
        String methodName = "myMethod";
        String shortArg = "short";
        // 62 alphanumeric characters + "??!!" = 66 characters (exceeds the 64‑char limit)
        String longArg = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789??!!";
        Object[] args = new Object[]{ shortArg, longArg };

        // Expected truncation: first 64 characters of longArg + "..."
        String expectedTruncated = longArg.substring(0, 64) + "...";
        // MetaUtils quotes string arguments and wraps the whole argument list in brackets.
        String expected = methodName + "([\"short\"  \"" + expectedTruncated + "\"])";
        assertEquals("The log message should contain the truncated long argument", expected,
                MetaUtils.getLogMessage(methodName, args));

        // 2. Null args array should be treated as no arguments
        assertEquals("null args should produce empty parentheses", "noArgs()",
                MetaUtils.getLogMessage("noArgs", null));

        // 3. Empty args array should also produce empty parentheses
        assertEquals("empty args array should produce empty parentheses", "empty()",
                MetaUtils.getLogMessage("empty", new Object[0]));

        // 4. Arguments containing null values should be rendered as the literal string "null"
        Object[] mixed = new Object[]{ null, "value" };
        // Null is rendered as the word null, strings are quoted, whole list is bracketed.
        assertEquals("null argument should be rendered as the word null", "mix([null  \"value\"])",
                MetaUtils.getLogMessage("mix", mixed));

        // 5. Null method name should be rendered as the literal string "null"
        assertEquals("null method name should be rendered as the word null",
                "null()", MetaUtils.getLogMessage(null, new Object[0]));
    }
}
