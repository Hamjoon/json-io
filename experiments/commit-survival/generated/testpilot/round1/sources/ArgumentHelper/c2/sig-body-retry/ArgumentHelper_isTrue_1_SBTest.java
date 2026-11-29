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

        // String values – the current implementation treats all strings as false
        assertFalse(ArgumentHelper.isTrue("true"));
        assertFalse(ArgumentHelper.isTrue("TRUE"));
        assertFalse(ArgumentHelper.isTrue("TrUe"));
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("yes"));
        assertFalse(ArgumentHelper.isTrue(""));

        // Numeric values – the current implementation treats all numbers as false
        assertFalse(ArgumentHelper.isTrue(1));
        assertFalse(ArgumentHelper.isTrue(123L));
        assertFalse(ArgumentHelper.isTrue(0.5));
        assertFalse(ArgumentHelper.isTrue(0));
        assertFalse(ArgumentHelper.isTrue(0.0));

        // Other object types
        assertFalse(ArgumentHelper.isTrue(new Object()));

        // Null handling
        assertFalse(ArgumentHelper.isTrue(null));
    }
}
