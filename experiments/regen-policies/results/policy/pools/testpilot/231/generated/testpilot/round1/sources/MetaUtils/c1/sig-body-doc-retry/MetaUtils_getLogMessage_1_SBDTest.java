package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SBDTest {

    @Test
    public void testGetLogMessage() {
        // Arrange
        String methodName = "testMethod";
        String shortArg = "short";
        String longArg = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

        // MetaUtils truncates each argument to 64 characters and appends "..."
        // It also surrounds String arguments with double‑quotes, separates arguments with a single space,
        // encloses the whole argument list in square brackets, and appends "..." after the closing bracket.
        String truncatedLong = longArg.substring(0, 64);
        Object[] args = new Object[] { shortArg, null, longArg };

        // Act
        String result = MetaUtils.getLogMessage(methodName, args);

        // Build the expected string using the same formatting rules as MetaUtils
        StringBuilder expectedBuilder = new StringBuilder();
        expectedBuilder.append(methodName).append("([");
        // short string argument – quoted
        expectedBuilder.append('"').append(shortArg).append('"');
        expectedBuilder.append(' ');
        // null argument – literal null (no quotes)
        expectedBuilder.append("null");
        expectedBuilder.append(' ');
        // long string argument – quoted and truncated
        expectedBuilder.append('"').append(truncatedLong).append('"');
        expectedBuilder.append("]...)");

        String expected = expectedBuilder.toString();

        // Assert
        assertEquals("The formatted log message does not match the expected output.", expected, result);
    }
}
