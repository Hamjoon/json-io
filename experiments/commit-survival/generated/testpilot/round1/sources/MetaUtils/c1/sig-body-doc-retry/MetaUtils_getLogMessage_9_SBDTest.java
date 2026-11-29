package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_9_SBDTest {

    @Test
    public void testGetLogMessage() {
        // Simple case – short method name and a couple of arguments
        // MetaUtils.getLogMessage uses var‑args, so we pass the arguments directly
        String simple = MetaUtils.getLogMessage("foo", "a", 123);
        assertEquals("foo(a, 123)", simple);

        // Long case – the resulting string should be truncated to the default max length (64)
        String longArg = "thisIsAVeryLongArgumentThatWillExceedTheMaximumLengthOfTheLogMessageAndShouldBeTruncated";
        // Pass the argument directly (not wrapped in an extra array)
        String longResult = MetaUtils.getLogMessage("longMethod", longArg);

        // Build the expected string using the same truncation logic that MetaUtils employs
        StringBuilder sb = new StringBuilder();
        sb.append("longMethod(").append(longArg).append(')');
        String expected = sb.toString();

        int maxLength = 64; // default max length used by MetaUtils
        if (expected.length() > maxLength) {
            expected = expected.substring(0, maxLength - 3) + "...";
        }

        assertEquals(expected, longResult);
    }
}
