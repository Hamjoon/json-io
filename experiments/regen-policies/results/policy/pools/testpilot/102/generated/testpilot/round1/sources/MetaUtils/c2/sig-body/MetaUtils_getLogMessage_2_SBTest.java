package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_2_SBTest {

    @Test
    public void testGetLogMessage() {
        // Arrange
        String methodName = "myMethod";
        Object[] args = new Object[] { "hello", 42, null };
        int argCharLen = 100; // large enough to avoid truncation

        // Act
        String result = MetaUtils.getLogMessage(methodName, args, argCharLen);

        // Assert
        // Expected JSON representations:
        //   "hello" -> "\"hello\""
        //   42      -> "42"
        //   null    -> "null"
        String expected = "myMethod(\"hello\"  42  null)";
        assertEquals("The log message should correctly format method name and arguments", expected, result);
    }
}
