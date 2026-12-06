package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_STest {

    @Test
    public void testGetLogMessage() {
        // Normal case with a mixture of values, including null and an array
        String methodName = "testMethod";
        Object[] args = new Object[]{
                "abc",
                123,
                null,
                new int[]{1, 2}
        };

        String actual = MetaUtils.getLogMessage(methodName, args);

        // Basic structural checks – we don't rely on the exact formatting because
        // MetaUtils may quote strings or use spaces instead of commas.
        assertTrue("Result should start with method name and opening parenthesis",
                actual.startsWith(methodName + "("));
        assertTrue("Result should end with closing parenthesis", actual.endsWith(")"));
        assertTrue("Result should contain the string argument (quoted or not)",
                actual.contains("abc"));
        assertTrue("Result should contain the integer argument",
                actual.contains("123"));
        assertTrue("Result should contain the literal null",
                actual.contains("null"));
        // The array may be rendered as [1, 2] or [1,2]; accept either.
        assertTrue("Result should contain the array representation",
                actual.contains("[1, 2]") || actual.contains("[1,2]"));

        // Edge case: args is null – should produce an empty parameter list
        String expectedNoArgs = methodName + "()";
        String actualNoArgs = MetaUtils.getLogMessage(methodName, null);
        assertEquals("Log message should handle null args as empty list", expectedNoArgs, actualNoArgs);
    }
}
