package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_9_STest {

    @Test
    public void testGetLogMessage() {
        // Test with a mixture of normal values, numbers and a null argument.
        // MetaUtils formats String arguments with quotes and groups non‑null
        // arguments that are not arrays inside brackets, leaving a trailing
        // "null" argument outside the brackets.
        String mixed = MetaUtils.getLogMessage("testMethod", new Object[]{"abc", 123, null});
        assertEquals("testMethod([\"abc\", 123] null)", mixed);

        // Test with a null argument array – should produce an empty argument list.
        String noArgs = MetaUtils.getLogMessage("noArgs", null);
        assertEquals("noArgs()", noArgs);
    }
}
