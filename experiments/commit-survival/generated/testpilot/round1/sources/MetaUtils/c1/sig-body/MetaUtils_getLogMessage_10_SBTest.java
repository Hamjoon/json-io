package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_10_SBTest {

    @Test
    public void testGetLogMessage() {
        // Arrange
        String methodName = "myMethod";
        Object[] args = new Object[]{"abc", 123, null};
        int argCharLen = 10; // large enough to avoid truncation

        // Act
        String result = MetaUtils.getLogMessage(methodName, args, argCharLen);

        // Assert
        // Expected format: methodName(arg1  arg2  arg3)
        // getJsonStringToMaxLength for a String adds quotes, for numbers and null it returns the literal.
        String expected = "myMethod(\"abc\"  123  null)";
        assertEquals(expected, result);
    }
}
