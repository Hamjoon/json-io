package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class MetaUtils_getLogMessage_2_STest {

    @Test
    public void testGetLogMessage() {
        // 1. Normal case with truncation
        String method1 = "foo";
        Object[] args1 = new Object[] { "short", "this is a very long string" };
        int limit = 5;
        String expected1 = "foo(short, this ...)";
        assertEquals(expected1, MetaUtils.getLogMessage(method1, args1, limit));

        // 2. Null args array should produce empty parentheses
        String method2 = "bar";
        Object[] args2 = null;
        String expected2 = "bar()";
        assertEquals(expected2, MetaUtils.getLogMessage(method2, args2, limit));

        // 3. Args containing null values should be rendered as the literal "null"
        String method3 = "baz";
        Object[] args3 = new Object[] { null, "abc" };
        String expected3 = "baz(null, abc)";
        assertEquals(expected3, MetaUtils.getLogMessage(method3, args3, limit));
    }
}
