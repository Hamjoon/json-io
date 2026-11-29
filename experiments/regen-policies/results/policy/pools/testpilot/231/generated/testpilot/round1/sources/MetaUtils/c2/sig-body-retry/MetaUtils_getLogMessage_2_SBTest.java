package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_2_SBTest {

    @Test
    public void testGetLogMessage() {
        // Scenario 1: multiple arguments with truncation
        String methodName = "myMethod";
        Object[] args = new Object[]{12345, 67};
        int argCharLen = 3; // limit length of each argument's string representation

        String result = MetaUtils.getLogMessage(methodName, args, argCharLen);
        // Expected: "myMethod(123[...]  67)"
        assertEquals("myMethod(123[...]  67)", result);

        // Scenario 2: no arguments
        String noArgMethod = "noArgs";
        Object[] emptyArgs = new Object[0];
        String noArgResult = MetaUtils.getLogMessage(noArgMethod, emptyArgs, 10);
        // Expected: "noArgs()"
        assertEquals("noArgs()", noArgResult);
    }
}
