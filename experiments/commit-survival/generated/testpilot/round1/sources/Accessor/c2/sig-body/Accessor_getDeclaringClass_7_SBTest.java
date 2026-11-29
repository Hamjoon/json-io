package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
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

        // Accessor most likely has a constructor that accepts a Field.
        // Use reflection to obtain it (covers package‑private or non‑public constructors).
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Field.class);
        ctor.setAccessible(true);
        Accessor accessor = ctor.newInstance(field);

        // The Accessor should report the declaring class of the wrapped field.
        assertEquals("Accessor#getDeclaringClass should return the class that declares the field",
                     Sample.class, accessor.getDeclaringClass());
    }
}
