package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Accessor#getFieldOrMethodName()}.
 */
public class Accessor_getFieldOrMethodName_11_SDTest {

    // Simple class used for reflection in the test
    private static class Sample {
        public int sampleField;
        public void sampleMethod() { }
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // ----- Test with a field -----
        Field field = Sample.class.getDeclaredField("sampleField");
        // The Accessor constructor now requires additional parameters.
        // For a field we can pass null for the MethodHandle and the other
        // String/boolean arguments because they are not used when a Field
        // instance is supplied.
        Accessor fieldAccessor = new Accessor(field, null, null, null, false, false);
        assertEquals("sampleField", fieldAccessor.getFieldOrMethodName());

        // ----- Test with a method -----
        Method method = Sample.class.getDeclaredMethod("sampleMethod");
        // Obtain a MethodHandle for the method; the other arguments can be null/false.
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);
        Accessor methodAccessor = new Accessor(null, methodHandle, null, null, false, false);
        assertEquals("sampleMethod", methodAccessor.getFieldOrMethodName());
    }
}
