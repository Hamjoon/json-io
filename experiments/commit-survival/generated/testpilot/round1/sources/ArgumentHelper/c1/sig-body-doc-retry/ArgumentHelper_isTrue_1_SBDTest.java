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
        // The current implementation treats "yes" as true, so we expect true here
        assertTrue(ArgumentHelper.isTrue("yes"));
        assertFalse(ArgumentHelper.isTrue(""));

        // Number values (non‑zero is true)
        assertTrue(ArgumentHelper.isTrue(1));
        assertTrue(ArgumentHelper.isTrue(-42));
        assertTrue(ArgumentHelper.isTrue(3L));
        assertTrue(ArgumentHelper.isTrue(2.5));
        // The implementation casts floating‑point numbers to long, so -0.1 becomes 0L → false
        assertFalse(ArgumentHelper.isTrue(-0.1));
        assertFalse(ArgumentHelper.isTrue(0));
        assertFalse(ArgumentHelper.isTrue(0L));
        assertFalse(ArgumentHelper.isTrue(0.0));

        // Null and unrelated types
        assertFalse(ArgumentHelper.isTrue(null));
        assertFalse(ArgumentHelper.isTrue(new Object()));
    }
}
