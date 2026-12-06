package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        assertTrue(ArgumentHelper.isTrue(-42));
        assertTrue(ArgumentHelper.isTrue(0.0001d));
        assertTrue(ArgumentHelper.isTrue(Short.valueOf((short)5)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(123L)));

        // Negative cases – should return false
        assertFalse(ArgumentHelper.isTrue(false));
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("yes"));
        assertFalse(ArgumentHelper.isTrue("no"));
        assertFalse(ArgumentHelper.isTrue(""));
        assertFalse(ArgumentHelper.isTrue(0));
        assertFalse(ArgumentHelper.isTrue(0L));
        assertFalse(ArgumentHelper.isTrue(0.0f));
        assertFalse(ArgumentHelper.isTrue(null));
        assertFalse(ArgumentHelper.isTrue(new Object()));
    }
}
