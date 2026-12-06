package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Fixed test for Accessor#getFieldOrMethodName().
 * The Accessor class does not have a simple (Field) or (Method) constructor.
 * Instead it provides a constructor that requires a Field, a MethodHandle,
 * the member name, a declaring class name, and two boolean flags.
 * This test supplies the appropriate arguments (using {@code null} where a
 * value is not needed) so that the Accessor can be instantiated for both a
 * field and a method.
 */
public class Accessor_getFieldOrMethodName_11_SBTest {

    @Test
    public void testGetFieldOrMethodName() throws Exception {
        // Sample class with a field and a method to be used for the test
        class Sample {
            public int myField;
            public void myMethod() { }
        }

        // Obtain the reflective objects
        Field field = Sample.class.getField("myField");
        Method method = Sample.class.getMethod("myMethod");

        // Create a MethodHandle for the method (required by the Accessor constructor)
        MethodHandle methodHandle = MethodHandles.lookup().unreflect(method);

        // Construct Accessor instances using the full constructor signature
        // For the field accessor we do not need a MethodHandle, so we pass null.
        Accessor fieldAccessor = new Accessor(field, null, field.getName(), null, false, false);

        // For the method accessor we pass null for the Field argument.
        Accessor methodAccessor = new Accessor(null, methodHandle, method.getName(), null, false, false);

        // Verify that getFieldOrMethodName returns the correct names
        assertEquals("myField", fieldAccessor.getFieldOrMethodName());
        assertEquals("myMethod", methodAccessor.getFieldOrMethodName());
    }
}
