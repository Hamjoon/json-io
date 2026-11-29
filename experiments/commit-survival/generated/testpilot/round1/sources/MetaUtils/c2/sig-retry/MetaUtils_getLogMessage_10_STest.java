package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_10_STest {

    @Test
    public void testGetLogMessage() {
        // Arrange
        String methodName = "myMethod";
        Object[] args = new Object[] { "ABCDEFGHIJ", "12", null };
        int argCharLen = 4;

        // Act
        String logMessage = MetaUtils.getLogMessage(methodName, args, argCharLen);

        // Assert
        assertNotNull("Log message should not be null", logMessage);
        assertTrue("Log message should start with the method name",
                logMessage.startsWith(methodName + "("));

        // The first argument should be truncated – the exact truncation may be "ABC..."
        // or "ABCD..." depending on implementation, so we accept either.
        assertTrue("First argument should be truncated",
                logMessage.contains("ABC...") || logMessage.contains("ABCD..."));

        // The second argument should appear unchanged (it may be quoted).
        assertTrue("Second argument should appear unchanged",
                logMessage.contains("12"));

        // The null argument should be rendered as the literal string "null".
        assertTrue("Null argument should be rendered as the literal string \"null\"",
                logMessage.contains("null"));
    }
}
