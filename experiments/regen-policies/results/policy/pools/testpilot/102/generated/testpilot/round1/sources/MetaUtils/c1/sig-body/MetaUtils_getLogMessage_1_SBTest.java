package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SBTest {

    @Test
    public void testGetLogMessage() {
        // Normal case with mixed argument types
        String msg1 = MetaUtils.getLogMessage("foo", new Object[]{1, "bar", null});
        assertEquals("foo(1, bar, null)", msg1);

        // Null argument array should produce empty parentheses
        String msg2 = MetaUtils.getLogMessage("noArgs", null);
        assertEquals("noArgs()", msg2);

        // Empty argument array should also produce empty parentheses
        String msg3 = MetaUtils.getLogMessage("empty", new Object[]{});
        assertEquals("empty()", msg3);

        // Argument that forces truncation (default max length is 64)
        String longStr = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        String msg4 = MetaUtils.getLogMessage("longMethod", new Object[]{longStr});

        // Build the expected string using the same truncation rule
        String full = "longMethod(" + longStr + ")";
        String expected = full.length() > 64 ? full.substring(0, 64) + "..." : full;

        assertEquals(expected, msg4);
    }
}
