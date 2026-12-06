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
        assertEquals("myMethod(abc, 42, null, [1, 2, 3])", mixedResult);

        // Null argument array should produce just the method name with empty parentheses
        String nullArgsResult = MetaUtils.getLogMessage("noArgs", null);
        assertEquals("noArgs()", nullArgsResult);

        // Empty argument array should also produce empty parentheses
        String emptyArgsResult = MetaUtils.getLogMessage("empty", new Object[0]);
        assertEquals("empty()", emptyArgsResult);
    }
}
