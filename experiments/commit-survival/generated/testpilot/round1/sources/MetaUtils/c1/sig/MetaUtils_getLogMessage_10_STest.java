package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_10_STest {

    @Test
    public void testGetLogMessage() {
        // Test normal arguments with truncation and null handling
        String methodName = "myMethod";
        Object[] args = new Object[] {
                "short",
                "this is a very long string that should be truncated",
                null
        };
        int argCharLen = 10; // limit each argument's string representation to 10 characters

        String result = MetaUtils.getLogMessage(methodName, args, argCharLen);
        // Expected format: methodName(arg1, arg2, arg3)
        // arg1 = "short" (no truncation)
        // arg2 = first 10 chars + "..." => "this is a ..."
        // arg3 = "null"
        String expected = "myMethod(short, this is a ..., null)";
        assertEquals("Log message should correctly format and truncate arguments", expected, result);

        // Test when args array is null – should produce empty parentheses
        String resultNoArgs = MetaUtils.getLogMessage("noArgsMethod", null, 5);
        assertEquals("noArgsMethod()", resultNoArgs);
    }
}
