package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_isTrue_1_STest {

    @Test
    public void testIsTrue() {
        // String representations that should be true (case‑insensitive, trimmed)
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("yes"));
        assertTrue(ArgumentHelper.isTrue("YES"));
        assertTrue(ArgumentHelper.isTrue("on"));
        assertTrue(ArgumentHelper.isTrue("ON"));
        assertTrue(ArgumentHelper.isTrue("1"));
        assertTrue(ArgumentHelper.isTrue("  1  ")); // whitespace should be trimmed

        // Values that should be false
        assertFalse(ArgumentHelper.isTrue(null));
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("FALSE"));
        assertFalse(ArgumentHelper.isTrue("no"));
        assertFalse(ArgumentHelper.isTrue("NO"));
        assertFalse(ArgumentHelper.isTrue("off"));
        assertFalse(ArgumentHelper.isTrue("OFF"));
        assertFalse(ArgumentHelper.isTrue("0"));
        assertFalse(ArgumentHelper.isTrue("randomString"));
        assertFalse(ArgumentHelper.isTrue(new Object()));
    }
}
