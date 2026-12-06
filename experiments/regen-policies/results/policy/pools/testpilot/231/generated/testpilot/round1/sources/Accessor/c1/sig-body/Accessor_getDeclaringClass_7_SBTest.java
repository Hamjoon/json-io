package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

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

        // Create the Accessor wrapping that field
        Accessor accessor = new Accessor(field);

        // Verify that getDeclaringClass() returns the class that actually declares the field
        assertEquals("Accessor should report the declaring class of the wrapped field",
                     Sample.class,
                     accessor.getDeclaringClass());
    }
}
