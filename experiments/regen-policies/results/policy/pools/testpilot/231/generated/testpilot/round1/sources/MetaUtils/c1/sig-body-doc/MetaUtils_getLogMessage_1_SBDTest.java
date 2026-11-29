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
        // The implementation truncates each argument to 64 characters and appends "..."
        String expectedLongArg = longArg.substring(0, 64) + "...";
        Object[] args = new Object[] { shortArg, null, longArg };

        // Act
        String result = MetaUtils.getLogMessage(methodName, args);

        // Assert
        String expected = methodName + "(" + shortArg + ", null, " + expectedLongArg + ")";
        assertEquals("The formatted log message does not match the expected output.", expected, result);
    }
}
