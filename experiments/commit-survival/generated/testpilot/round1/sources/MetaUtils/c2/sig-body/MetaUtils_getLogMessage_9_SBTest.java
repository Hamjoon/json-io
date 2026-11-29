package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_9_SBTest {

    @Test
    public void testGetLogMessage() {
        // Simple, non‑truncated case
        String simple = MetaUtils.getLogMessage("simpleMethod",
                new Object[]{"abc", 1, null});
        assertEquals("simpleMethod(abc, 1, null)", simple);

        // Truncation case – the generated message should be cut to 64 characters
        // and have an ellipsis appended.
        String longArg = new String(new char[100]).replace('\0', 'x'); // 100 'x' characters
        String result = MetaUtils.getLogMessage("longMethod",
                new Object[]{longArg});

        // Build the expected string using the same truncation logic that MetaUtils uses.
        String full = "longMethod(" + longArg + ")";
        String expected = full.length() > 64 ? full.substring(0, 64) + "..." : full;

        assertEquals(expected, result);
        // The truncated message must end with the ellipsis.
        assertTrue(result.endsWith("..."));
        // The total length must not exceed 64 characters of content plus the three‑character ellipsis.
        assertTrue(result.length() <= 67);
    }
}
