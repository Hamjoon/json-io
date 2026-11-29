package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link EnumClassFactory#fromString(Class, String)}.
 */
public class EnumClassFactory_fromString_2_STest {

    // Sample enum used for testing – it must be static (enums are implicitly static)
    private enum SampleEnum {
        ONE,
        TWO
    }

    /**
     * Helper subclass that makes the protected {@code fromString} method public so the test
     * can call it without using reflection. This also guarantees that the exact method
     * implementation used by the library is exercised.
     */
    private static class TestableEnumClassFactory extends EnumClassFactory {
        @SuppressWarnings("unchecked")
        public <E extends Enum<E>> E fromStringPublic(Class<E> enumType, String value) {
            // The original method returns Object, so we cast the result to the enum type.
            return (E) super.fromString(enumType, value);
        }
    }

    /**
     * Verifies that {@code EnumClassFactory#fromString}:
     * <ul>
     *   <li>converts a valid enum name to the corresponding constant,</li>
     *   <li>returns {@code null} when the supplied string is {@code null}, and</li>
     *   <li>throws {@link JsonIoException} for an unknown enum name.</li>
     * </ul>
     */
    @Test
    public void testFromString() {
        TestableEnumClassFactory factory = new TestableEnumClassFactory();

        // 1. Valid enum name should return the corresponding constant
        SampleEnum result = factory.fromStringPublic(SampleEnum.class, "ONE");
        assertEquals(SampleEnum.ONE, result);

        // 2. Null string should result in null (the implementation treats null as no value)
        SampleEnum nullResult = factory.fromStringPublic(SampleEnum.class, null);
        assertNull(nullResult);

        // 3. Unknown enum name should cause a JsonIoException
        try {
            factory.fromStringPublic(SampleEnum.class, "THREE");
            fail("Expected JsonIoException for unknown enum constant");
        } catch (JsonIoException e) {
            // Expected exception – verify the message contains the unknown value
            assertTrue(e.getMessage().contains("THREE"));
        }
    }
}
