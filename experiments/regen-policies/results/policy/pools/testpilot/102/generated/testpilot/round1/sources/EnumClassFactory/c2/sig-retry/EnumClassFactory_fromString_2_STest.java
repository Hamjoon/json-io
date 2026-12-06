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
        ONE,
        TWO
    }

    @Test
    public void testFromString() {
        EnumClassFactory factory = new EnumClassFactory();

        // ----- happy path: valid enum name -----
        assertEquals(TestEnum.ONE, factory.fromString(TestEnum.class, "ONE"));
        assertEquals(TestEnum.TWO, factory.fromString(TestEnum.class, "TWO"));

        // ----- null string should raise JsonIoException (Enum.valueOf throws NPE) -----
        try {
            factory.fromString(TestEnum.class, null);
            fail("Expected JsonIoException for null enum name");
        } catch (JsonIoException e) {
            // The underlying cause is a NullPointerException; we just verify the wrapper exception.
            assertThat(e.getMessage(), Matchers.containsString("null"));
        }

        // ----- invalid enum name should raise JsonIoException -----
        try {
            factory.fromString(TestEnum.class, "THREE");
            fail("Expected JsonIoException for unknown enum constant");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("Invalid enum value"));
        }

        // ----- non‑enum class should raise JsonIoException -----
        try {
            factory.fromString(String.class, "anything");
            fail("Expected JsonIoException for non‑enum class");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), Matchers.containsString("Class is not an enum"));
        }
    }
}
