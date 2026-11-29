package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_2_STest {

    @Test
    public void testGetLogMessage() {
        // Scenario 1: normal arguments with truncation and a null element
        String methodName = "myMethod";
        Object[] args = new Object[]{
                "short",
                "this is a very long argument that should be truncated",
                null
        };
        int argCharLen = 10; // truncate after 10 characters

        String expected = "myMethod(short, this is a ..., null)";
        String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);
        assertEquals("Log message should correctly format and truncate arguments", expected, actual);

        // Scenario 2: null argument array should produce empty parentheses
        String methodNameNoArgs = "noArgs";
        String expectedNoArgs = "noArgs()";
        String actualNoArgs = MetaUtils.getLogMessage(methodNameNoArgs, null, argCharLen);
        assertEquals("Log message should handle null args array", expectedNoArgs, actualNoArgs);
    }
}
