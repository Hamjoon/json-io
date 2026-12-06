package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#isMethod()}.
 */
public class Accessor_isMethod_5_STest {

    // Simple class used for reflection – contains one field and one method.
    private static class Sample {
        public int sampleField;

        public void sampleMethod() {
            // no‑op
        }
    }

    @Test
    public void testIsMethod() throws Exception {
        // Obtain reflective objects for the field and the method.
        Field field = Sample.class.getField("sampleField");
        Method method = Sample.class.getMethod("sampleMethod");

        // Accessor has a package‑private constructor that accepts an AccessibleObject.
        // Use reflection to obtain it.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(java.lang.reflect.AccessibleObject.class);
        ctor.setAccessible(true);

        // Create Accessor instances for both the field and the method.
        Accessor fieldAccessor = ctor.newInstance(field);
        Accessor methodAccessor = ctor.newInstance(method);

        // Verify the behaviour of isMethod().
        assertFalse("Accessor created from a Field should report isMethod() == false",
                fieldAccessor.isMethod());

        assertTrue("Accessor created from a Method should report isMethod() == true",
                methodAccessor.isMethod());
    }
}
