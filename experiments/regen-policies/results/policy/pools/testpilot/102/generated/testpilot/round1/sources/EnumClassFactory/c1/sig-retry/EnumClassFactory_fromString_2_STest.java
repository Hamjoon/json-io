package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected EnumClassFactory#fromString(Class<?>, String) method.
 */
public class EnumClassFactory_fromString_2_STest {

    // Simple enum used for testing
    private enum TestEnum { FOO, BAR }

    // Subclass that exposes the protected method for testing
    private static class TestFactory extends EnumClassFactory {
        Enum<?> callFromString(Class<?> c, String s) {
            return super.fromString(c, s);
        }
    }

    @Test
    public void testFromString() {
        TestFactory factory = new TestFactory();

        // ----- happy path: exact match -----
        Enum<?> result = factory.callFromString(TestEnum.class, "FOO");
        assertEquals(TestEnum.FOO, result);

        // ----- null string should throw NullPointerException (as Enum.valueOf does) -----
        try {
            factory.callFromString(TestEnum.class, null);
            fail("Expected NullPointerException for null enum name");
        } catch (NullPointerException e) {
            // expected – nothing to assert further
        }

        // ----- unknown value should raise JsonIoException -----
        try {
            factory.callFromString(TestEnum.class, "UNKNOWN");
            fail("Expected JsonIoException for unknown enum value");
        } catch (JsonIoException e) {
            // Verify that the exception message mentions the enum type and the bad value
            assertThat(e.getMessage(),
                       Matchers.allOf(
                           Matchers.containsString(TestEnum.class.getName()),
                           Matchers.containsString("UNKNOWN")));
        }
    }
}
