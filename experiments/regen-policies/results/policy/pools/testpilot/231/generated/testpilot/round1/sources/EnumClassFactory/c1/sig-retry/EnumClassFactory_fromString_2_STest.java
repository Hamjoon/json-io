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
    private enum SampleEnum {
        ONE,
        TWO
    }

    /**
     * Subclass that makes the protected {@code fromString} method public for testing.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {
        @Override
        public Enum<?> fromString(Class<?> c, String s) {
            // delegate to the protected implementation in the superclass
            return super.fromString(c, s);
        }
    }

    @Test
    public void testFromString() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();

        // ---- happy path: valid enum name ----
        Enum<?> result = factory.fromString(SampleEnum.class, "ONE");
        assertEquals(SampleEnum.ONE, result);

        // ---- error path: unknown enum name should raise IllegalArgumentException ----
        try {
            factory.fromString(SampleEnum.class, "UNKNOWN");
            fail("Expected IllegalArgumentException for unknown enum constant");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the enum type and the bad value
            assertThat(e.getMessage(), Matchers.containsString("SampleEnum"));
            assertThat(e.getMessage(), Matchers.containsString("UNKNOWN"));
        }

        // ---- null handling: null string should return null ----
        assertNull(factory.fromString(SampleEnum.class, null));
    }
}
