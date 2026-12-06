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
        assertFalse(ArgumentHelper.isTrue("yes"));   // not recognised as true

        // Number values (non‑zero is true)
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(-5)));
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));

        // Other object types and null (should be false)
        assertFalse(ArgumentHelper.isTrue(new Object()));
        assertFalse(ArgumentHelper.isTrue(null));
    }
}
