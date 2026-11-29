package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.EnumClassFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_fromString_2_SBTest {

    // Simple enum for testing purposes
    private enum SampleEnum {
        ONE, TWO
    }

    // Subclass to expose the protected fromString method
    private static class TestEnumClassFactory extends EnumClassFactory {
        public Enum callFromString(Class<?> c, String s) {
            return super.fromString(c, s);
        }
    }

    @Test
    public void testFromString() {
        TestEnumClassFactory factory = new TestEnumClassFactory();

        // Valid conversion
        Enum result = factory.callFromString(SampleEnum.class, "ONE");
        assertEquals(SampleEnum.ONE, result);

        // Invalid name should throw IllegalArgumentException
        try {
            factory.callFromString(SampleEnum.class, "THREE");
            fail("Expected IllegalArgumentException for unknown enum constant");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Null name should throw NullPointerException
        try {
            factory.callFromString(SampleEnum.class, null);
            fail("Expected NullPointerException for null enum name");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
