package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_9_SDTest {

    @Test
    public void testGetLogMessage() {
        // Test a typical method signature with several argument types
        String msg1 = MetaUtils.getLogMessage(
                "doStuff",
                new Object[]{123, "abc", null, new int[]{1, 2}});
        // Expected format: methodName(arg1, arg2, ..., argN)
        // Strings are rendered without quotes, arrays use java.util.Arrays.toString()
        assertEquals("doStuff(123, abc, null, [1, 2])", msg1);

        // Test the case where the argument array itself is null (no arguments)
        String msg2 = MetaUtils.getLogMessage("noArgs", null);
        assertEquals("noArgs()", msg2);
    }
}
