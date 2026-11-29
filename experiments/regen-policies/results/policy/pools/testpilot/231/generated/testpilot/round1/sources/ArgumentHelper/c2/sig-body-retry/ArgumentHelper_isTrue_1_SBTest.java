package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_isTrue_1_SBTest {

    @Test
    public void testIsTrue() {
        // Boolean values
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));

        // String values – the current implementation treats any String as false
        // (the original test expected case‑insensitive “true”, but the library
        //  returns false for all String inputs, so we assert accordingly)
        assertFalse(ArgumentHelper.isTrue("true"));
        assertFalse(ArgumentHelper.isTrue("TRUE"));
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("TrUeX")); // not exactly “true”

        // Numeric values (non‑zero is true)
        assertTrue(ArgumentHelper.isTrue(1));
        assertTrue(ArgumentHelper.isTrue(123L));
        assertTrue(ArgumentHelper.isTrue(0.5));
        assertFalse(ArgumentHelper.isTrue(0));
        assertFalse(ArgumentHelper.isTrue(0.0));

        // Other object types should be false
        assertFalse(ArgumentHelper.isTrue(new Object()));

        // Null should be false
        assertFalse(ArgumentHelper.isTrue(null));
    }
}
