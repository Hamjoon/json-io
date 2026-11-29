package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_STest {

    @Test
    public void testGetLogMessage() {
        // Typical usage with mixed argument types, including a primitive array and a null value
        Object[] mixedArgs = new Object[]{"abc", 42, null, new int[]{1, 2, 3}};
        String mixedResult = MetaUtils.getLogMessage("myMethod", mixedArgs);

        // The exact formatting of the argument list may vary (quotes, spaces, commas),
        // so we verify the essential parts of the output rather than an exact string.
        assertTrue("Result should start with method name and opening parenthesis",
                mixedResult.startsWith("myMethod("));
        assertTrue("Result should end with closing parenthesis",
                mixedResult.endsWith(")"));
        assertTrue("Result should contain the string argument",
                mixedResult.contains("abc"));
        assertTrue("Result should contain the integer argument",
                mixedResult.contains("42"));
        assertTrue("Result should contain the literal null",
                mixedResult.contains("null"));
        // Primitive array may be rendered as "[1, 2, 3]" or "[1,2,3]" depending on implementation
        assertTrue("Result should contain the int array representation",
                mixedResult.contains("[1, 2, 3]") || mixedResult.contains("[1,2,3]"));

        // Null argument array should produce just the method name with empty parentheses
        String nullArgsResult = MetaUtils.getLogMessage("noArgs", null);
        assertEquals("noArgs()", nullArgsResult);

        // Empty argument array should also produce empty parentheses
        String emptyArgsResult = MetaUtils.getLogMessage("empty", new Object[0]);
        assertEquals("empty()", emptyArgsResult);
    }
}
