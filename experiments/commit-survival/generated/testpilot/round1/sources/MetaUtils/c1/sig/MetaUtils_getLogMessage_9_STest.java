package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_9_STest {

    @Test
    public void testGetLogMessage() {
        // Simple case with mixed argument types, including a primitive array
        String methodName = "myMethod";
        Object[] args = new Object[] { "foo", 42, null, new int[] {1, 2} };
        String expected = "myMethod(foo, 42, null, [1, 2])";
        assertEquals(expected, MetaUtils.getLogMessage(methodName, args));

        // No arguments (empty array)
        assertEquals("myMethod()", MetaUtils.getLogMessage(methodName, new Object[0]));

        // Null argument array (should be treated as no arguments)
        assertEquals("myMethod()", MetaUtils.getLogMessage(methodName, null));

        // Null method name with arguments
        String expectedNullMethod = "null(foo)";
        assertEquals(expectedNullMethod, MetaUtils.getLogMessage(null, new Object[] { "foo" }));
    }
}
