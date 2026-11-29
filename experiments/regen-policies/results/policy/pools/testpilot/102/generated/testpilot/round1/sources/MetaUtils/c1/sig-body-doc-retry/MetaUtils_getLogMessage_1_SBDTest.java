package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SBDTest {

    @Test
    public void testGetLogMessage() {
        // ----- normal, non‑truncated case -----
        String methodName = "simple";
        Object[] args = new Object[] { 1, "two", null };
        // MetaUtils quotes string arguments, so the expected format includes quotes.
        String expected = "simple(1, \"two\", null)";
        String actual = MetaUtils.getLogMessage(methodName, args);
        assertEquals("The formatted log message should match the expected representation",
                     expected, actual);

        // ----- truncated case (default max length is 64) -----
        // Build a long argument list that will exceed the default limit.
        String longString = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Object[] longArgs = new Object[5];
        for (int i = 0; i < longArgs.length; i++) {
            longArgs[i] = longString + i; // each element ~62 chars, total > 64
        }
        String longMessage = MetaUtils.getLogMessage("longMethod", longArgs);
        // The implementation truncates and appends "..."
        assertTrue("Truncated message should end with ellipsis", longMessage.endsWith("..."));
        // Ensure the message is not longer than the allowed limit + ellipsis (64 + 3)
        assertTrue("Truncated message should not exceed max length + ellipsis",
                   longMessage.length() <= 64 + 3);
        // The beginning of the message should still contain the method name and opening parenthesis
        assertTrue("Truncated message should start with the method name and '('",
                   longMessage.startsWith("longMethod("));
    }
}
