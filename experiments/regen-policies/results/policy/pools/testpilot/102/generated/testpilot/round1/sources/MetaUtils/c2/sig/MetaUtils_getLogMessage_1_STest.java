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
        String expected = "testMethod(abc, 123, null, [1, 2])";
        String actual = MetaUtils.getLogMessage(methodName, args);
        assertEquals("Log message should correctly format mixed arguments", expected, actual);

        // Edge case: args is null – should produce an empty parameter list
        String expectedNoArgs = "testMethod()";
        String actualNoArgs = MetaUtils.getLogMessage(methodName, null);
        assertEquals("Log message should handle null args as empty list", expectedNoArgs, actualNoArgs);
    }
}
