package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_9_SBDTest {

    @Test
    public void testGetLogMessage() {
        // 1. Normal case – simple method name with two arguments
        String normal = MetaUtils.getLogMessage("foo", new Object[]{"a", "b"});
        assertEquals("foo(a, b)", normal);

        // 2. Null argument array – should produce an empty parameter list
        String nullArgs = MetaUtils.getLogMessage("bar", null);
        assertEquals("bar()", nullArgs);

        // 3. Empty argument array – also produces an empty parameter list
        String emptyArgs = MetaUtils.getLogMessage("baz", new Object[0]);
        assertEquals("baz()", emptyArgs);

        // 4. Truncation – the resulting string must be limited to 64 characters
        // Build a long argument that forces truncation
        StringBuilder longBuilder = new StringBuilder();
        for (int i = 0; i < 30; i++) {
            longBuilder.append("x");
        }
        String longArg = longBuilder.toString(); // 30 characters
        // The method name plus parentheses plus two long arguments will exceed 64 chars
        String truncated = MetaUtils.getLogMessage("veryLongMethodName", new Object[]{longArg, longArg, longArg});
        // The result must end with "..."
        assertTrue("Expected truncation with trailing ellipsis", truncated.endsWith("..."));
        // And its length must be exactly 64 characters (the default limit)
        assertEquals(64, truncated.length());
    }
}
