package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link MetaUtils#getLogMessage(String, Object[], int)}.
 */
public class MetaUtils_getLogMessage_2_SBTest {

    @Test
    public void testGetLogMessage() {
        // ----- scenario 1: normal arguments, no truncation -----
        String methodName = "myMethod";
        Object[] args = new Object[] { "abc", 123, null };
        int maxLen = 100; // large enough to avoid truncation

        String result = MetaUtils.getLogMessage(methodName, args, maxLen);

        // Expected JSON representations:
        //   "abc"   -> "\"abc\""
        //   123     -> "123"
        //   null    -> "null"
        // The method concatenates them with two spaces between each and trims the trailing spaces.
        String expected = "myMethod(\"abc\"  123  null)";
        assertEquals("Log message should match expected format when no truncation occurs", expected, result);

        // ----- scenario 2: argument string longer than maxLen, causing truncation -----
        Object[] longArgs = new Object[] { "abcdefghij", 42 };
        int smallMaxLen = 5; // force truncation of the string argument

        String truncatedResult = MetaUtils.getLogMessage(methodName, longArgs, smallMaxLen);

        // The JSON representation of the long string is "\"abcdefghij\"".
        // With maxLen = 5 the implementation should keep the first 5 characters and append "...".
        // Thus we expect something like "\"abcd...".
        // Verify the beginning of the result and that it ends with the closing parenthesis.
        assertThat("Result should start with the method name and opening parenthesis",
                truncatedResult, Matchers.startsWith("myMethod("));
        assertThat("Truncated string argument should be present",
                truncatedResult, Matchers.containsString("\"abcd...\""));
        assertThat("Result should end with a closing parenthesis",
                truncatedResult, Matchers.endsWith(")"));
        // Also ensure the integer argument is rendered correctly and not truncated.
        assertThat("Integer argument should appear unchanged",
                truncatedResult, Matchers.containsString("42"));
    }
}
