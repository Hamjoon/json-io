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
        // Expected format based on MetaUtils implementation:
        // methodName([ "arg1" "arg2" ] arg3)
        // - Strings are quoted
        // - Each string is truncated to argCharLen characters, then "..." is appended
        // - Arguments are separated by a single space inside the brackets
        // - Null values are rendered as the literal "null"
        String expected = "myMethod([\"short\" \"this is a...\" ] null)";
        assertEquals("Log message should correctly format and truncate arguments", expected, result);

        // Test when args array is null – should produce empty parentheses
        String resultNoArgs = MetaUtils.getLogMessage("noArgsMethod", null, 5);
        assertEquals("noArgsMethod()", resultNoArgs);
    }
}
