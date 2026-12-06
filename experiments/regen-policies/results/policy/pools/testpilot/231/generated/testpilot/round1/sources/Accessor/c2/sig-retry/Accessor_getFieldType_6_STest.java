package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;

/**
 * Tests for {@link Accessor#getFieldType()}.
 */
public class Accessor_getFieldType_6_STest {

    // Simple class used to obtain a field for the test.
    private static class Sample {
        private String name;
    }

    @Test
    public void testGetFieldType() throws Exception {
        // Obtain the declared field "name" from the Sample class.
        Field field = Sample.class.getDeclaredField("name");

        // Create an Accessor for that field.  The Accessor constructor requires
        // several additional arguments; for this test only the field is relevant,
        // so we pass null/false for the remaining parameters.
        Accessor accessor = new Accessor(
                field,               // the field to wrap
                (MethodHandle) null, // MethodHandle (not used here)
                null,                // getter name (unused)
                null,                // setter name (unused)
                false,               // isGetter (unused)
                false                // isSetter (unused)
        );

        // Verify that getFieldType returns the exact type of the field.
        Class<?> fieldType = accessor.getFieldType();

        assertEquals("Accessor should report the field's declared type",
                     String.class, fieldType);
    }
}
