package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_SBTest {

    @Test
    public void testGetActualFieldName() {
        // A simple class with a private field to reflect on.
        class Sample {
            private int myField;
        }

        try {
            // Obtain the Field object for the private field.
            Field field = Sample.class.getDeclaredField("myField");

            // Create an Accessor that wraps the field.
            // The Accessor constructor requires a MethodHandle, two Strings and two booleans.
            // For this test we only need the field name, so we can safely pass null/false for the
            // other arguments.
            MethodHandle dummyGetter = null;                     // not used in this test
            String fieldName = field.getName();                  // "myField"
            String fieldType = field.getType().getName();        // e.g., "int"
            boolean isGetter = false;
            boolean isSetter = false;

            Accessor accessor = new Accessor(field, dummyGetter, fieldName, fieldType, isGetter, isSetter);

            // Verify that the accessor reports the correct field name.
            assertEquals("myField", accessor.getActualFieldName());
        } catch (NoSuchFieldException e) {
            fail("The test field 'myField' could not be found via reflection.");
        }
    }
}
