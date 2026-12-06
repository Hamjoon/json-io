package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

public class Resolver_isConvertable_14_SBTest {

    @Test
    public void testIsConvertable() {
        // Known convertable type (java.util.Date is listed in Resolver's convertableValues)
        assertTrue("Date should be reported as convertable", Resolver.isConvertable(Date.class));

        // A type that is not in the convertable list (e.g., String)
        assertFalse("String should NOT be reported as convertable", Resolver.isConvertable(String.class));
    }
}
