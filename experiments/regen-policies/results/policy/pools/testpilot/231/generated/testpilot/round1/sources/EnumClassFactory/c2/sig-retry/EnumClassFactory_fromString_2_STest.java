package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnumClassFactory#fromString(Class, String)}.
 */
public class EnumClassFactory_fromString_2_STest {

    // Simple enum used for testing
    private enum TestEnum {
        ONE, TWO, THREE
    }

    @Test
    public void testFromString() {
        EnumClassFactory factory = new EnumClassFactory();

        // Valid enum name should be resolved correctly
        Enum<?> result = factory.fromString(TestEnum.class, "ONE");
        assertEquals(TestEnum.ONE, result);

        // Invalid enum name should result in an IllegalArgumentException
        // (EnumClassFactory currently delegates to Enum.valueOf which throws this)
        try {
            factory.fromString(TestEnum.class, "FOUR");
            fail("Expected IllegalArgumentException for unknown enum constant");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the unknown value
            assertThat(e.getMessage(), Matchers.containsString("FOUR"));
        }

        // Null string should result in a NullPointerException
        try {
            factory.fromString(TestEnum.class, null);
            fail("Expected NullPointerException for null enum name");
        } catch (NullPointerException e) {
            // Verify that the exception message mentions null
            assertThat(e.getMessage(), Matchers.containsString("null"));
        }
    }
}
