package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_isTrue_1_SBDTest {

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
        assertFalse(ArgumentHelper.isTrue("yes")); // not recognised as true

        // Numeric values
        assertTrue(ArgumentHelper.isTrue(1));          // int non‑zero
        assertTrue(ArgumentHelper.isTrue(42L));       // long non‑zero
        assertTrue(ArgumentHelper.isTrue(3.14));      // double non‑zero
        assertFalse(ArgumentHelper.isTrue(0));        // zero int
        assertFalse(ArgumentHelper.isTrue(0L));       // zero long
        assertFalse(ArgumentHelper.isTrue(0.0));      // zero double

        // Null and unrelated types
        assertFalse(ArgumentHelper.isTrue(null));
        assertFalse(ArgumentHelper.isTrue(new Object()));
    }
}
