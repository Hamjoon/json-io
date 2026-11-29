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
        // Expected format: methodName(arg1, arg2, arg3)
        // arg1 is longer than argCharLen, so it should be truncated to first 4 chars + "..."
        // arg2 is shorter than argCharLen, so it should appear unchanged
        // null should be rendered as the literal string "null"
        String expected = "myMethod(ABCD..., 12, null)";
        assertEquals("The log message should be correctly formatted and truncated", expected, logMessage);
    }
}
