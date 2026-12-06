package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.EnumClassFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_fromString_2_SBTest {

    // Simple enum for testing
    private enum Sample {
        ONE, TWO
    }

    @Test
    public void testFromString() {
        // EnumClassFactory is protected; we can instantiate it via an anonymous subclass
        EnumClassFactory factory = new EnumClassFactory() {};

        // ---- happy path: valid enum name ----
        Enum<?> result = factory.fromString(Sample.class, "ONE");
        assertEquals(Sample.ONE, result);

        // ---- error path: unknown enum name ----
        try {
            factory.fromString(Sample.class, "THREE");
            fail("Expected IllegalArgumentException for unknown enum constant");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---- error path: null enum name ----
        try {
            factory.fromString(Sample.class, null);
            fail("Expected NullPointerException for null enum name");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
