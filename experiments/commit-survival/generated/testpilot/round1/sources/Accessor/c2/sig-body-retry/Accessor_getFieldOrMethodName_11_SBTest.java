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
public class Accessor_getFieldOrMethodName_11_SBTest {

    // Simple class used to obtain a field and a method via reflection.
    private static class Sample {
        public int myField;
        public void myMethod() {}
    }

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Obtain the reflective objects.
        Field field = Sample.class.getDeclaredField("myField");
        Method method = Sample.class.getDeclaredMethod("myMethod");

        // Build Accessor for the field.
        Accessor fieldAccessor = new Accessor(
                field,                                 // the Field
                null,                                  // no MethodHandle for a field
                field.getName(),                       // name of the field
                field.getType().getName(),             // type of the field
                false,                                 // not a getter
                false);                                // not a setter

        // Build Accessor for the method.
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);
        Accessor methodAccessor = new Accessor(
                null,                                  // no Field for a method
                methodHandle,                          // MethodHandle for the method
                method.getName(),                      // name of the method
                method.getReturnType().getName(),      // return type of the method
                true,                                  // treat as a getter (irrelevant for name)
                false);                                // not a setter

        // Verify that the accessor returns the correct name.
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
