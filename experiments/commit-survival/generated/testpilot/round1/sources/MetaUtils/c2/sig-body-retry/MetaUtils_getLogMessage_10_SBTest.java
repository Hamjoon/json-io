package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_10_SBTest {

    @Test
    public void testGetLogMessage() {
        // First scenario: two arguments
        String methodName = "myMethod";
        Object[] args = new Object[]{"abc", 123};
        int argCharLen = 10; // large enough to avoid truncation
        String result = MetaUtils.getLogMessage(methodName, args, argCharLen);
        // Expected format: methodName(arg1  arg2)
        assertEquals("myMethod(abc  123)", result);

        // Second scenario: no arguments
        Object[] emptyArgs = new Object[0];
        String emptyResult = MetaUtils.getLogMessage(methodName, emptyArgs, argCharLen);
        assertEquals("myMethod()", emptyResult);
    }
}
