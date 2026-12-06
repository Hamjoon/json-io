package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_9_STest {

    @Test
    public void testGetLogMessage_MixedArguments() {
        // Simple case with mixed argument types, including a primitive array
        String methodName = "myMethod";
        Object[] args = new Object[] { "foo", 42, null, new int[] {1, 2} };
        String result = MetaUtils.getLogMessage(methodName, args);

        // Verify the overall shape of the message
        assertTrue("Result should start with method name and opening parenthesis",
                result.startsWith("myMethod("));
        assertTrue("Result should end with closing parenthesis",
                result.endsWith(")"));

        // Verify that each argument appears in the output (format may vary)
        assertTrue("String argument should be present (quoted or not)",
                result.contains("foo"));
        assertTrue("Integer argument should be present",
                result.contains("42"));
        assertTrue("Null argument should be present",
                result.contains("null"));
        // Primitive array may be rendered as [1, 2] or [1,2] – accept either
        assertTrue("Primitive int array should be present",
                result.contains("[1, 2]") || result.contains("[1,2]"));
    }

    @Test
    public void testGetLogMessage_NoArguments() {
        // No arguments (empty array)
        String result = MetaUtils.getLogMessage("myMethod", new Object[0]);
        assertEquals("myMethod()", result);
    }

    @Test
    public void testGetLogMessage_NullArgumentArray() {
        // Null argument array (should be treated as no arguments)
        String result = MetaUtils.getLogMessage("myMethod", null);
        assertEquals("myMethod()", result);
    }

    @Test
    public void testGetLogMessage_NullMethodName() {
        // Null method name with a single argument
        String result = MetaUtils.getLogMessage(null, new Object[] { "foo" });
        // The method name part should be the literal string "null"
        assertTrue("Result should start with \"null(\"", result.startsWith("null("));
        assertTrue("Result should contain the argument", result.contains("foo"));
        assertTrue("Result should end with a closing parenthesis", result.endsWith(")"));
    }
}
