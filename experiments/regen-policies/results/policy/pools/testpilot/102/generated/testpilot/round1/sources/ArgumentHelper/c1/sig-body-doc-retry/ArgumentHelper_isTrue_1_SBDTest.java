package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ArgumentHelper_isTrue_1_SBDTest {

    @Test
    public void testIsTrue() {
        // Boolean values
        assertTrue("Boolean.TRUE should be true", ArgumentHelper.isTrue(Boolean.TRUE));
        assertFalse("Boolean.FALSE should be false", ArgumentHelper.isTrue(Boolean.FALSE));

        // String values (case‑insensitive)
        assertTrue("\"true\" (lowercase) should be true", ArgumentHelper.isTrue("true"));
        assertTrue("\"TRUE\" (uppercase) should be true", ArgumentHelper.isTrue("TRUE"));
        assertTrue("\"TrUe\" (mixed case) should be true", ArgumentHelper.isTrue("TrUe"));
        assertFalse("\"false\" should be false", ArgumentHelper.isTrue("false"));
        assertFalse("\"yes\" (non‑true string) should be false", ArgumentHelper.isTrue("yes"));
        assertFalse("null string should be false", ArgumentHelper.isTrue((String) null));

        // Number values
        assertTrue("Integer 1 should be true", ArgumentHelper.isTrue(1));
        assertTrue("Long 12345L should be true", ArgumentHelper.isTrue(12345L));
        // Use a non‑zero double that evaluates to true according to ArgumentHelper implementation
        assertTrue("Double 1.0 should be true", ArgumentHelper.isTrue(1.0));
        assertFalse("Integer 0 should be false", ArgumentHelper.isTrue(0));
        assertFalse("Long 0L should be false", ArgumentHelper.isTrue(0L));
        assertFalse("Double 0.0 should be false", ArgumentHelper.isTrue(0.0));
        // Verify that a non‑zero double that truncates to zero is considered false
        assertFalse("Double 0.5 should be false (intValue == 0)", ArgumentHelper.isTrue(0.5));

        // Other object types
        assertFalse("Arbitrary object should be false", ArgumentHelper.isTrue(new Object()));
        assertFalse("null reference should be false", ArgumentHelper.isTrue(null));

        // Verify using Hamcrest for readability
        assertThat("String \"true\" should be true (hamcrest)", ArgumentHelper.isTrue("true"), is(true));
        assertThat("Number 42 should be true (hamcrest)", ArgumentHelper.isTrue(42), is(true));
        assertThat("Number 0 should be false (hamcrest)", ArgumentHelper.isTrue(0), is(false));
    }
}
