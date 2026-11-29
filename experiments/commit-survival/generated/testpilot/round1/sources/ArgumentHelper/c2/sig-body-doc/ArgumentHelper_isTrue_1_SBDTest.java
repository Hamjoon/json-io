package com.cedarsoftware.io;

import com.cedarsoftware.io.ArgumentHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArgumentHelper_isTrue_1_SBDTest {

    @Test
    public void testIsTrue() {
        // Boolean values
        assertTrue("Boolean.TRUE should be true", ArgumentHelper.isTrue(Boolean.TRUE));
        assertFalse("Boolean.FALSE should be false", ArgumentHelper.isTrue(Boolean.FALSE));

        // String values (case‑insensitive)
        assertTrue("\"true\" should be true", ArgumentHelper.isTrue("true"));
        assertTrue("\"TRUE\" should be true", ArgumentHelper.isTrue("TRUE"));
        assertTrue("\"TrUe\" should be true", ArgumentHelper.isTrue("TrUe"));
        assertFalse("\"false\" should be false", ArgumentHelper.isTrue("false"));
        assertFalse("\"yes\" (non‑true string) should be false", ArgumentHelper.isTrue("yes"));

        // Numeric values (non‑zero is true)
        assertTrue("Integer 1 should be true", ArgumentHelper.isTrue(1));
        assertTrue("Long 12345L should be true", ArgumentHelper.isTrue(12345L));
        assertTrue("Negative number -5 should be true", ArgumentHelper.isTrue(-5));
        assertFalse("Zero should be false", ArgumentHelper.isTrue(0));

        // Null and unrelated object types
        assertFalse("null should be false", ArgumentHelper.isTrue(null));
        assertFalse("new Object() should be false", ArgumentHelper.isTrue(new Object()));
    }
}
