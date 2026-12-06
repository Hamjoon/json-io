package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class ArgumentHelper_isTrue_1_SDTest {

    @Test
    public void testIsTrue() {
        // Positive cases – should return true
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));          // Boolean true
        assertTrue(ArgumentHelper.isTrue("true"));               // lower‑case string
        assertTrue(ArgumentHelper.isTrue("TRUE"));               // upper‑case string
        assertTrue(ArgumentHelper.isTrue("TrUe"));               // mixed‑case string
        assertTrue(ArgumentHelper.isTrue(1));                    // positive int
        assertTrue(ArgumentHelper.isTrue(0.0001d));               // positive double
        assertTrue(ArgumentHelper.isTrue(Short.valueOf((short)5)));// positive short
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(123L)));   // positive long

        // Negative cases – should return false
        assertFalse(ArgumentHelper.isTrue(false));               // primitive false
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));       // Boolean false
        assertFalse(ArgumentHelper.isTrue("false"));            // lower‑case false string
        assertFalse(ArgumentHelper.isTrue("yes"));               // not recognised as true by this implementation
        assertFalse(ArgumentHelper.isTrue("no"));                // not recognised as true
        assertFalse(ArgumentHelper.isTrue(""));                  // empty string
        assertFalse(ArgumentHelper.isTrue(0));                   // zero int
        assertFalse(ArgumentHelper.isTrue(0L));                  // zero long
        assertFalse(ArgumentHelper.isTrue(0.0f));                // zero float
        assertFalse(ArgumentHelper.isTrue(null));                // null reference
        assertFalse(ArgumentHelper.isTrue(new Object()));        // unrelated object
        assertFalse(ArgumentHelper.isTrue(-42));                 // negative number – not considered true
    }
}
