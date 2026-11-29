package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.EnumClassFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnumClassFactory_fromString_2_SBTest {

    // Sample enum for testing
    private enum SampleEnum {
        ONE,
        TWO
    }

    @Test
    public void testFromString() {
        EnumClassFactory factory = new EnumClassFactory();

        // Positive case: valid enum name
        Enum result = factory.fromString(SampleEnum.class, "ONE");
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be instance of SampleEnum", result instanceof SampleEnum);
        assertEquals("Enum value should be ONE", SampleEnum.ONE, result);

        // Negative case: invalid enum name should throw IllegalArgumentException
        try {
            factory.fromString(SampleEnum.class, "THREE");
            fail("Expected IllegalArgumentException for unknown enum constant");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Null name should throw NullPointerException
        try {
            factory.fromString(SampleEnum.class, null);
            fail("Expected NullPointerException for null enum name");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
