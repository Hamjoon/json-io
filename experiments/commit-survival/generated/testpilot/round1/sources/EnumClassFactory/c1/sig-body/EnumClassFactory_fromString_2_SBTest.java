package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.EnumClassFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_fromString_2_SBTest {

    // Sample enum for testing
    private enum TestEnum {
        ONE,
        TWO
    }

    @Test
    public void testFromString() {
        // EnumClassFactory is not abstract in the current source, but if it ever becomes abstract,
        // an anonymous subclass will still allow us to instantiate it.
        EnumClassFactory factory = new EnumClassFactory() {};

        // ---- happy path: valid enum constant name ----
        Enum<?> result = factory.fromString(TestEnum.class, "ONE");
        assertEquals(TestEnum.ONE, result);

        // ---- error path: unknown enum constant name ----
        try {
            factory.fromString(TestEnum.class, "THREE");
            fail("Expected IllegalArgumentException for unknown enum constant");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---- error path: null enum name ----
        try {
            factory.fromString(TestEnum.class, null);
            fail("Expected NullPointerException for null enum name");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // ---- error path: null enum class ----
        try {
            factory.fromString(null, "ONE");
            fail("Expected NullPointerException for null enum class");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
