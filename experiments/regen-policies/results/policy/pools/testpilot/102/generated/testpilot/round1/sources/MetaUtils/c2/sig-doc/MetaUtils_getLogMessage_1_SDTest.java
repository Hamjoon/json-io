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

        String expected = "myMethod(test, 123, null, [1, 2])";
        String actual = MetaUtils.getLogMessage(methodName, args);
        assertEquals("Log message should format method name and arguments correctly", expected, actual);

        // Test with a null argument array – should produce an empty parameter list.
        String expectedNoArgs = "myMethod()";
        String actualNoArgs = MetaUtils.getLogMessage(methodName, null);
        assertEquals("Log message should handle null args array as empty parameter list", expectedNoArgs, actualNoArgs);
    }
}
