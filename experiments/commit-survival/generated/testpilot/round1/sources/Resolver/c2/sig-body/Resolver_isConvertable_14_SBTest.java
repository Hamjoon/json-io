package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Date;

public class Resolver_isConvertable_14_SBTest {

    @Test
    public void testIsConvertable() {
        Resolver resolver = new Resolver();

        // Known convertable type (java.util.Date is listed in Resolver's convertableValues)
        assertTrue("Date should be reported as convertable", resolver.isConvertable(Date.class));

        // A type that is not in the convertable list (e.g., String)
        assertFalse("String should NOT be reported as convertable", resolver.isConvertable(String.class));
    }
}
