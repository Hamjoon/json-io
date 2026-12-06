package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_2_SBTest {

    @Test
    public void testGetLogMessage() {
        // Scenario 1: multiple arguments, normal length (no truncation)
        String methodName = "myMethod";
        Object[] args = new Object[] { "abc", 123, null };
        int argCharLen = 10; // large enough to avoid truncation for these values

        // Build the expected string using the public getJsonString method,
        // which yields the same result as the private getJsonStringToMaxLength
        // when the length limit is not reached.
        StringBuilder expectedBuilder = new StringBuilder();
        expectedBuilder.append(methodName).append('(');
        for (Object arg : args) {
            expectedBuilder.append(MetaUtils.getJsonString(arg));
            expectedBuilder.append("  ");
        }
        // Trim the trailing spaces and close the parenthesis
        String expected = expectedBuilder.toString().trim() + ')';

        String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);
        assertEquals("Log message with multiple arguments should match expected format",
                     expected, actual);

        // Scenario 2: empty argument list – should produce methodName()
        String methodName2 = "noArgsMethod";
        Object[] emptyArgs = new Object[0];
        int anyLen = 5;

        String expectedEmpty = methodName2 + "()";
        String actualEmpty = MetaUtils.getLogMessage(methodName2, emptyArgs, anyLen);
        assertEquals("Log message with no arguments should be methodName()", expectedEmpty, actualEmpty);
    }
}
