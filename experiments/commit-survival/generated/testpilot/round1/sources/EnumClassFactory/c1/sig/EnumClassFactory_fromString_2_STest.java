package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Tests for {@link EnumClassFactory#fromString(Class, String)}.
 */
public class EnumClassFactory_fromString_2_STest {

    // Sample enum used for testing
    private enum SampleEnum {
        ONE,
        TWO
    }

    /**
     * Verifies that {@code EnumClassFactory#fromString} correctly converts a valid enum name,
     * returns {@code null} for a {@code null} string, and throws {@link JsonIoException}
     * for an unknown enum name.
     */
    @Test
    public void testFromString() throws Exception {
        EnumClassFactory factory = new EnumClassFactory();

        // Access the protected method via reflection
        Method fromString = EnumClassFactory.class.getDeclaredMethod("fromString", Class.class, String.class);
        fromString.setAccessible(true);

        // 1. Valid enum name should return the corresponding constant
        Enum<?> result = (Enum<?>) fromString.invoke(factory, SampleEnum.class, "ONE");
        assertEquals(SampleEnum.ONE, result);

        // 2. Null string should result in null (the implementation treats null as no value)
        Enum<?> nullResult = (Enum<?>) fromString.invoke(factory, SampleEnum.class, null);
        assertNull(nullResult);

        // 3. Unknown enum name should cause a JsonIoException
        try {
            fromString.invoke(factory, SampleEnum.class, "THREE");
            fail("Expected JsonIoException for unknown enum constant");
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getTargetException();
            assertTrue("Expected cause to be JsonIoException", cause instanceof JsonIoException);
        }
    }
}
