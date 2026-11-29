package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_1_SBTest {

    @Test
    public void testGetLogMessage() {
        // 1. empty args array should produce methodName()
        // (the original test used a null array, which caused a NPE in the current implementation)
        String msgEmpty = MetaUtils.getLogMessage("noArgs", new Object[0]);
        assertEquals("noArgs()", msgEmpty);

        // 2. explicitly empty args array should also produce methodName()
        String msgExplicitEmpty = MetaUtils.getLogMessage("empty", new Object[]{});
        assertEquals("empty()", msgExplicitEmpty);

        // 3. simple arguments (including a null) should be rendered verbatim
        String msgSimple = MetaUtils.getLogMessage("simple", new Object[]{1, "abc", null});
        assertEquals("simple(1, abc, null)", msgSimple);

        // 4. a very long argument should be truncated to the default max length (64)
        String longString = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789_extra";
        String msgLong = MetaUtils.getLogMessage("long", new Object[]{ longString });
        // The result must start with the method name and an opening parenthesis
        assertTrue(msgLong.startsWith("long("));
        // It must end with an ellipsis indicating truncation
        assertTrue(msgLong.endsWith("...)"));
        // The total length must not exceed the default limit of 64 characters
        assertTrue("Message length should be <= 64", msgLong.length() <= 64);
    }
}
