package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_2_STest {

    @Test
    public void testGetLogMessage() {
        // Use a large limit to avoid any truncation so we can verify the exact format.
        int limit = 10_000;

        // 1. Normal case – arguments are rendered as a JSON array.
        String method1 = "foo";
        Object[] args1 = new Object[] { "short", "this is a very long string" };
        String expected1 = "foo([\"short\",\"this is a very long string\"])";
        assertEquals(expected1, MetaUtils.getLogMessage(method1, args1, limit));

        // 2. Null args array should produce empty parentheses.
        String method2 = "bar";
        Object[] args2 = null;
        String expected2 = "bar()";
        assertEquals(expected2, MetaUtils.getLogMessage(method2, args2, limit));

        // 3. Args containing null values should be rendered as the literal JSON null.
        String method3 = "baz";
        Object[] args3 = new Object[] { null, "abc" };
        String expected3 = "baz([null,\"abc\"])";
        assertEquals(expected3, MetaUtils.getLogMessage(method3, args3, limit));
    }
}
