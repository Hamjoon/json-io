package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

/**
 * Tests for {@link Resolver#isConvertable(Class)}.
 */
public class Resolver_isConvertable_14_SBTest {

    @Test
    public void testIsConvertable() {
        // The method is static, so we can call it directly without an instance.
        // A type that is known to be in the internal convertableValues set.
        // java.util.Date is one of the standard convertable types used by the library.
        assertTrue("java.util.Date should be reported as convertable",
                Resolver.isConvertable(Date.class));

        // A type that is definitely not in the convertableValues set.
        assertFalse("java.lang.String should NOT be reported as convertable",
                Resolver.isConvertable(String.class));

        // Verify that a primitive wrapper that is not listed is also reported as non‑convertable.
        assertFalse("java.lang.Integer should NOT be reported as convertable",
                Resolver.isConvertable(Integer.class));
    }
}
