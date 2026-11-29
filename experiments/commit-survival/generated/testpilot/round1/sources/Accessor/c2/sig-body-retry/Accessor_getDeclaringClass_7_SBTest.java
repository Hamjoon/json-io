package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Accessor_getDeclaringClass_7_SBTest {

    // Simple class used to obtain a real Field instance for testing
    public static class Sample {
        public String name;
    }

    @Test
    public void testGetDeclaringClass() throws Exception {
        // Obtain the Field object for the 'name' field declared in Sample
        Field field = Sample.class.getDeclaredField("name");

        // Accessor provides a static factory method to create an accessor for a Field.
        Accessor accessor = Accessor.getAccessor(field);

        // The Accessor should report the declaring class of the wrapped field.
        assertEquals("Accessor#getDeclaringClass should return the class that declares the field",
                     Sample.class, accessor.getDeclaringClass());
    }
}
