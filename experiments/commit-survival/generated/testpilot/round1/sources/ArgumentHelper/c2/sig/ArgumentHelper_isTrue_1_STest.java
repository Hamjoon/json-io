package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArgumentHelper_isTrue_1_STest {

    @Test
    public void testIsTrue() {
        // Boolean values
        assertTrue(ArgumentHelper.isTrue(Boolean.TRUE));
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));

        // String representations (case‑insensitive)
        assertTrue(ArgumentHelper.isTrue("true"));
        assertTrue(ArgumentHelper.isTrue("TRUE"));
        assertTrue(ArgumentHelper.isTrue("yes"));
        assertTrue(ArgumentHelper.isTrue("YES"));
        assertTrue(ArgumentHelper.isTrue("on"));
        assertTrue(ArgumentHelper.isTrue("ON"));
        assertTrue(ArgumentHelper.isTrue("1"));
        assertTrue(ArgumentHelper.isTrue("  1  ")); // whitespace should be trimmed

        // Numeric representations
        assertTrue(ArgumentHelper.isTrue(Integer.valueOf(1)));
        assertTrue(ArgumentHelper.isTrue(Long.valueOf(1L)));
        assertTrue(ArgumentHelper.isTrue(Double.valueOf(1.0)));
        assertTrue(ArgumentHelper.isTrue(Float.valueOf(1.0f)));

        // Values that should be false
        assertFalse(ArgumentHelper.isTrue(null));
        assertFalse(ArgumentHelper.isTrue(Boolean.FALSE));
        assertFalse(ArgumentHelper.isTrue("false"));
        assertFalse(ArgumentHelper.isTrue("FALSE"));
        assertFalse(ArgumentHelper.isTrue("no"));
        assertFalse(ArgumentHelper.isTrue("NO"));
        assertFalse(ArgumentHelper.isTrue("off"));
        assertFalse(ArgumentHelper.isTrue("OFF"));
        assertFalse(ArgumentHelper.isTrue("0"));
        assertFalse(ArgumentHelper.isTrue(Integer.valueOf(0)));
        assertFalse(ArgumentHelper.isTrue(Long.valueOf(0L)));
        assertFalse(ArgumentHelper.isTrue(Double.valueOf(0.0)));
        assertFalse(ArgumentHelper.isTrue("randomString"));
        assertFalse(ArgumentHelper.isTrue(new Object()));
    }
}
