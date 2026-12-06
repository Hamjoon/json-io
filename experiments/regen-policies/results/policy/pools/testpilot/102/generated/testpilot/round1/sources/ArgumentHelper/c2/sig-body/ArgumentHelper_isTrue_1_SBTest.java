package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_isTrue_1_SBTest {

    @Test
    public void testIsTrue() {
        // Boolean values
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));

        // String values (case‑insensitive)
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("TrUe"));
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("yes"));
        assertFalse(ArgumentHelper.isTrue(""));

        // Numeric values (non‑zero is true)
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(-42)));
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));

        // Other object types and null
        assertFalse(ArgumentHelper.isTrue(new Object()));
        assertFalse(ArgumentHelper.isTrue(null));
    }
}
