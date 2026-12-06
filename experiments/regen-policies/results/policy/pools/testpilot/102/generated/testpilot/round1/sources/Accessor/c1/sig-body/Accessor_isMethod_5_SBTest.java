package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests the {@link Accessor#isMethod()} implementation.
 */
public class Accessor_isMethod_5_SBTest {

    // Simple class used to obtain a Method and a Field via reflection.
    private static class Sample {
        public int sampleField;

        public void sampleMethod() {
            // no‑op
        }
    }

    @Test
    public void testIsMethod() throws Exception {
        // Obtain a Method and a Field from the Sample class.
        Method method = Sample.class.getDeclaredMethod("sampleMethod");
        Field field = Sample.class.getDeclaredField("sampleField");

        // Create Accessor instances for each reflective object.
        Accessor methodAccessor = new Accessor(method);
        Accessor fieldAccessor = new Accessor(field);

        // Verify that the Accessor correctly reports its type.
        assertTrue("Accessor created from a Method should report isMethod() == true",
                methodAccessor.isMethod());

        assertFalse("Accessor created from a Field should report isMethod() == false",
                fieldAccessor.isMethod());
    }
}
