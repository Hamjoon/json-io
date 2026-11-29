package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_SBTest {

    // Simple class used to obtain a reflective Field instance.
    private static class Sample {
        // The field name we will verify.
        public int myTestField;
    }

    @Test
    public void testGetActualFieldName() throws Exception {
        // Obtain the Field object for Sample.myTestField
        Field field = Sample.class.getDeclaredField("myTestField");

        // The Accessor constructor requires several additional arguments.
        // For this test we are only interested in the field name, so we can
        // safely pass null/false for the remaining parameters.
        Accessor accessor = new Accessor(
                field,               // the field to wrap
                (MethodHandle) null, // MethodHandle – not needed for this test
                null,                // getter name – not needed
                null,                // setter name – not needed
                false,               // isGetter – not needed
                false                // isSetter – not needed
        );

        // The method under test should return the exact field name.
        String actualName = accessor.getActualFieldName();

        assertEquals("myTestField", actualName);
    }
}
