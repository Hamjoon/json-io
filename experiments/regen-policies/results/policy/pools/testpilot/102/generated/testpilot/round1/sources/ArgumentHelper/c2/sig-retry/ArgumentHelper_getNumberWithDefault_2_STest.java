package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;

import static org.junit.Assert.*;

public class ArgumentHelper_getNumberWithDefault_2_STest {

    @Test
    public void testGetNumberWithDefault_NullReturnsDefault() {
        Number defaultNum = Integer.valueOf(100);

        // When the object is null the default should be returned
        Number result = ArgumentHelper.getNumberWithDefault(null, defaultNum);
        assertSame("When the object is null the default should be returned", defaultNum, result);
    }

    @Test
    public void testGetNumberWithDefault_NumberIsReturnedUnchanged() {
        Number defaultNum = Integer.valueOf(100);
        Number intNum = Integer.valueOf(5);
        Number doubleNum = Double.valueOf(3.14);

        // Integer argument – should be returned unchanged (same instance or equal value)
        Number result = ArgumentHelper.getNumberWithDefault(intNum, defaultNum);
        assertEquals("Integer argument should retain its value", intNum.intValue(), result.intValue());

        // Double argument – should be returned unchanged (same instance or equal value)
        result = ArgumentHelper.getNumberWithDefault(doubleNum, defaultNum);
        assertEquals("Double argument should retain its value", doubleNum.doubleValue(), result.doubleValue(), 0.0);
    }

    @Test
    public void testGetNumberWithDefault_NonNumberThrowsClassCastException() {
        Number defaultNum = Integer.valueOf(100);
        Object nonNumber = "42";

        try {
            // The current implementation casts the argument to Number without checking,
            // so a non‑Number argument results in a ClassCastException.
            ArgumentHelper.getNumberWithDefault(nonNumber, defaultNum);
            fail("Expected ClassCastException when a non‑Number argument is supplied");
        } catch (ClassCastException e) {
            // Expected path – test passes
            assertTrue(e.getMessage().contains("java.lang.String cannot be cast to java.lang.Number"));
        }
    }
}
