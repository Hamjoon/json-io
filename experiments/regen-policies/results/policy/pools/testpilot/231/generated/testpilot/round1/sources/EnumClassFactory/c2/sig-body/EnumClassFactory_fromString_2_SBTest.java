package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.EnumClassFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_fromString_2_SBTest {

    // Simple enum for testing purposes
    private enum SampleEnum {
        ONE, TWO
    }

    @Test
    public void testFromString() {
        // Create an anonymous concrete instance of the protected EnumClassFactory
        EnumClassFactory factory = new EnumClassFactory() {};

        // ---- Positive case: valid enum name ----
        Enum<?> result = factory.fromString(SampleEnum.class, "ONE");
        assertNotNull("Result should not be null for a valid enum name", result);
        assertEquals("Enum constant should match the expected value", SampleEnum.ONE, result);

        // ---- Negative case: invalid enum name ----
        try {
            factory.fromString(SampleEnum.class, "THREE");
            fail("Expected IllegalArgumentException for an unknown enum constant");
        } catch (IllegalArgumentException e) {
            // Expected exception – verify the message contains the enum type name
            assertTrue(e.getMessage().contains(SampleEnum.class.getName()));
        }

        // ---- Negative case: null enum name ----
        try {
            factory.fromString(SampleEnum.class, null);
            fail("Expected NullPointerException when enum name is null");
        } catch (NullPointerException e) {
            // Expected exception – nothing else to assert
        }

        // ---- Negative case: null enum class ----
        try {
            factory.fromString(null, "ONE");
            fail("Expected NullPointerException when enum class is null");
        } catch (NullPointerException e) {
            // Expected exception – nothing else to assert
        }
    }
}
