package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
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

        // Build a MethodHandle for the method (required by the Accessor constructor).
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);

        // Create Accessor instances using the constructor signature required by the library.
        Accessor methodAccessor = new Accessor(
                /* field */               null,
                /* methodHandle */        methodHandle,
                /* name */                method.getName(),
                /* declaringClassName */  method.getDeclaringClass().getName(),
                /* isMethod */            true,
                /* isField */             false);

        Accessor fieldAccessor = new Accessor(
                /* field */               field,
                /* methodHandle */        null,
                /* name */                field.getName(),
                /* declaringClassName */  field.getDeclaringClass().getName(),
                /* isMethod */            false,
                /* isField */             true);

        // Verify that the Accessor correctly reports its type.
        assertTrue("Accessor created from a Method should report isMethod() == true",
                methodAccessor.isMethod());

        assertFalse("Accessor created from a Field should report isMethod() == false",
                fieldAccessor.isMethod());
    }
}
