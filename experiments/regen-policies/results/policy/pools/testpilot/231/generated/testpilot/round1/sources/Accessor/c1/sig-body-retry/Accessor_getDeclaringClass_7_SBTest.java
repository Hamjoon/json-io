package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.invoke.MethodHandle;

/**
 * Tests for {@link Accessor#getDeclaringClass()}.
 */
public class Accessor_getDeclaringClass_7_SBTest {

    // Simple class used to obtain a Field instance for testing.
    private static class Sample {
        public int sampleField;
    }

    @Test
    public void testGetDeclaringClass() throws Exception {
        // Obtain the Field object for Sample.sampleField
        Field field = Sample.class.getDeclaredField("sampleField");

        // Create the Accessor wrapping that field.
        // The Accessor constructor requires several additional arguments.
        // For the purpose of this test we only need the field itself,
        // so we can safely pass null/placeholder values for the remaining parameters.
        Accessor accessor = new Accessor(
                field,               // the field to wrap
                null,                // MethodHandle (not needed for this test)
                "",                  // placeholder String 1
                "",                  // placeholder String 2
                false,               // placeholder boolean 1
                false);              // placeholder boolean 2

        // Verify that getDeclaringClass() returns the class that actually declares the field
        assertEquals("Accessor should report the declaring class of the wrapped field",
                     Sample.class,
                     accessor.getDeclaringClass());
    }
}
