package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SDTest {

    @Test
    public void testGetLogMessage() {
        // Test with a typical set of arguments, including a String, an Integer, a null and an int array.
        String methodName = "myMethod";
        Object[] args = new Object[]{
                "test",
                123,
                null,
                new int[]{1, 2}
        };

        String actual = MetaUtils.getLogMessage(methodName, args);

        // Verify the overall structure
        assertTrue("Log message should start with method name and '('", actual.startsWith(methodName + "("));
        assertTrue("Log message should end with ')'", actual.endsWith(")"));

        // Verify that each argument appears in the output (format may vary, so we check for presence)
        assertTrue("Log message should contain the string argument", actual.contains("test"));
        assertTrue("Log message should contain the integer argument", actual.contains("123"));
        assertTrue("Log message should contain the null argument", actual.contains("null"));
        // The int array may be rendered as [1, 2] or similar; we check for the opening bracket and both numbers.
        assertTrue("Log message should contain the int array representation", actual.contains("[1") && actual.contains("2]"));

        // Test with a null argument array – should produce an empty parameter list.
        String expectedNoArgs = methodName + "()";
        String actualNoArgs = MetaUtils.getLogMessage(methodName, null);
        assertEquals("Log message should handle null args array as empty parameter list", expectedNoArgs, actualNoArgs);
    }
}
