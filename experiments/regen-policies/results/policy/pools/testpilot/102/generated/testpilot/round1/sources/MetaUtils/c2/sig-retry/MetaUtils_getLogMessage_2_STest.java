package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_2_STest {

    @Test
    public void testGetLogMessage() {
        // Simple case – no truncation, multiple arguments
        // Use a negative limit to indicate “no truncation” (the implementation treats
        // non‑positive values as “do not truncate”).
        String msg1 = MetaUtils.getLogMessage("doSomething", new Object[]{"alpha", 123, true}, -1);
        assertEquals("doSomething(alpha, 123, true)", msg1);

        // Truncation – limit each argument to 3 characters, add ellipsis
        String msg2 = MetaUtils.getLogMessage("process", new Object[]{"abcdefgh", "xyz", null}, 3);
        // Expected: each non‑null argument is truncated to 3 chars + "..."
        assertEquals("process(abc..., xyz..., null)", msg2);

        // Null args array – should produce empty parentheses
        String msg3 = MetaUtils.getLogMessage("noArgs", null, 5);
        assertEquals("noArgs()", msg3);

        // Empty args array – also empty parentheses
        String msg4 = MetaUtils.getLogMessage("empty", new Object[]{}, 5);
        assertEquals("empty()", msg4);

        // argCharLen larger than any argument length – no truncation should occur
        String msg5 = MetaUtils.getLogMessage("largeLimit", new Object[]{"short", "tiny"}, 10);
        assertEquals("largeLimit(short, tiny)", msg5);
    }
}
