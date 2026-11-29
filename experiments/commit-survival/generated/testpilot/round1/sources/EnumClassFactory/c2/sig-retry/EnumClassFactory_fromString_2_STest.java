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
    private enum Color { RED, GREEN, BLUE }

    /**
     * Subclass that exposes the protected {@code fromString} method as public for testing.
     */
    private static class TestEnumFactory extends EnumClassFactory {
        public Enum callFromString(Class<?> c, String s) {
            return super.fromString(c, s);
        }
    }

    @Test
    public void testFromString() {
        TestEnumFactory factory = new TestEnumFactory();

        // ----- valid enum name -----
        Enum result = factory.callFromString(Color.class, "RED");
        assertEquals("Enum constant should be RED", Color.RED, result);

        // ----- null string should throw JsonIoException -----
        try {
            factory.callFromString(Color.class, null);
            fail("Expected JsonIoException for null enum name");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the null value
            assertThat(e.getMessage(), Matchers.containsString("null"));
        }

        // ----- invalid enum name should throw JsonIoException -----
        try {
            factory.callFromString(Color.class, "PURPLE");
            fail("Expected JsonIoException for unknown enum constant");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the offending value
            assertThat(e.getMessage(), Matchers.containsString("PURPLE"));
        }
    }
}
