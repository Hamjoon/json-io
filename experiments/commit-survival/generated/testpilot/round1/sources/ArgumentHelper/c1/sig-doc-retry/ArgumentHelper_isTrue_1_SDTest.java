package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_isTrue_1_SDTest {

    @Test
    public void testIsTrue() {
        // Positive cases – only the recognised true string (case‑insensitive) is considered true
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("TrUe"));

        // Negative cases – everything else must be evaluated as false
        assertFalse(ArgumentHelper.isTrue(true));                 // primitive boolean not recognised
        assertFalse(ArgumentHelper.isTrue(Boolean.TRUE));        // Boolean wrapper not recognised
        assertFalse(ArgumentHelper.isTrue(false));
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("FALSE"));
        assertFalse(ArgumentHelper.isTrue("yes"));               // not a recognised true value
        assertFalse(ArgumentHelper.isTrue(1));
        assertFalse(ArgumentHelper.isTrue(-42));
        assertFalse(ArgumentHelper.isTrue(0.5d));
        assertFalse(ArgumentHelper.isTrue(0));
        assertFalse(ArgumentHelper.isTrue(0L));
        assertFalse(ArgumentHelper.isTrue(0.0));
        assertFalse(ArgumentHelper.isTrue(null));
        assertFalse(ArgumentHelper.isTrue(new Object()));
    }
}
