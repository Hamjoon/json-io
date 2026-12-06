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

        // Invalid enum name should result in a JsonIoException
        try {
            factory.fromString(TestEnum.class, "FOUR");
            fail("Expected JsonIoException for unknown enum constant");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the unknown value
            assertThat(e.getMessage(), Matchers.containsString("FOUR"));
        }

        // Null string should also result in a JsonIoException
        try {
            factory.fromString(TestEnum.class, null);
            fail("Expected JsonIoException for null enum name");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("null"));
        }
    }
}
