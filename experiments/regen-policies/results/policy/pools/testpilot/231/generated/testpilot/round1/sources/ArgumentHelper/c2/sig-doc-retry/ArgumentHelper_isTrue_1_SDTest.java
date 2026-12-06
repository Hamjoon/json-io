package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_isTrue_1_SDTest {

    @Test
    public void testIsTrue() {
        // Positive cases – should return true
        assertTrue(ArgumentHelper.isTrue(true));
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("TrUe"));
        assertTrue(ArgumentHelper.isTrue(1));
        assertTrue(ArgumentHelper.isTrue(42L));
        assertTrue(ArgumentHelper.isTrue(-3));

        // Negative cases – should return false
        assertFalse(ArgumentHelper.isTrue(false));
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("FALSE"));
        assertFalse(ArgumentHelper.isTrue("no"));
        assertFalse(ArgumentHelper.isTrue(""));
        assertFalse(ArgumentHelper.isTrue(0));
        assertFalse(ArgumentHelper.isTrue(0L));
        assertFalse(ArgumentHelper.isTrue(0.0));
        assertFalse(ArgumentHelper.isTrue(0.5));   // double values are evaluated via intValue() → 0, thus false
        assertFalse(ArgumentHelper.isTrue(null));
    }
}
