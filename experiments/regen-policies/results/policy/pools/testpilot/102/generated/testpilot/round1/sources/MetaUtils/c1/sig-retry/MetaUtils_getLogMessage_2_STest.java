package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_2_STest {

    @Test
    public void testGetLogMessage_WithVariousArguments() {
        // Scenario 1: normal arguments with truncation and a null element
        String methodName = "myMethod";
        Object[] args = new Object[]{
                "short",
                "this is a very long argument that should be truncated",
                null
        };
        int argCharLen = 10; // truncate after 10 characters

        String actual = MetaUtils.getLogMessage(methodName, args, argCharLen);

        // The exact formatting of MetaUtils.getLogMessage may include quotes,
        // brackets or other delimiters.  Instead of asserting an exact string,
        // we verify that the important parts are present and correctly truncated.
        assertTrue("Result should start with the method name and an opening parenthesis",
                actual.startsWith(methodName + "("));
        assertTrue("Result should contain the short argument unchanged",
                actual.contains("short"));
        assertTrue("Result should contain the truncated long argument (10 chars + ellipsis)",
                actual.contains("this is a ..."));
        assertTrue("Result should contain the literal 'null' for the null argument",
                actual.contains("null"));
        assertTrue("Result should end with a closing parenthesis",
                actual.endsWith(")"));
    }

    @Test
    public void testGetLogMessage_WithNullArgumentArray() {
        // Scenario 2: null argument array should produce empty parentheses
        String methodNameNoArgs = "noArgs";
        int argCharLen = 10; // value is irrelevant when args are null

        String actualNoArgs = MetaUtils.getLogMessage(methodNameNoArgs, null, argCharLen);
        assertEquals("Method with null args should produce empty parentheses",
                "noArgs()", actualNoArgs);
    }
}
