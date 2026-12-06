package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SBTest {

    @Test
    public void testGetLogMessage() {
        // 1. Normal case with multiple arguments – MetaUtils renders arguments as JSON.
        String msg1 = MetaUtils.getLogMessage("myMethod", new Object[] { "abc", 123, true });
        assertEquals("myMethod([\"abc\",123,true])", msg1);

        // 2. Null method name should be rendered as "null(...)" with JSON‑encoded arguments.
        String msg2 = MetaUtils.getLogMessage(null, new Object[] { "x" });
        assertEquals("null([\"x\"])", msg2);

        // 3. Null args array should be rendered as empty parentheses.
        String msg3 = MetaUtils.getLogMessage("noArgsMethod", null);
        assertEquals("noArgsMethod()", msg3);

        // 4. Empty args array should also be rendered as empty parentheses.
        String msg4 = MetaUtils.getLogMessage("emptyArgs", new Object[0]);
        assertEquals("emptyArgs()", msg4);

        // 5. Truncation: create a long argument list that exceeds the default max length (64).
        // The expected behavior (based on MetaUtils implementation) is to truncate and append "...".
        StringBuilder longBuilder = new StringBuilder();
        for (int i = 0; i < 20; i++) {
            longBuilder.append("arg").append(i);
            if (i < 19) longBuilder.append(", ");
        }
        String longArgs = longBuilder.toString();
        String msg5 = MetaUtils.getLogMessage("longMethod", new Object[] { longArgs });
        // The result should start with the method name and be no longer than 67 characters (64 + "...").
        assertTrue(msg5.startsWith("longMethod("));
        assertTrue(msg5.length() <= 67);
        assertTrue(msg5.endsWith("..."));
    }
}
